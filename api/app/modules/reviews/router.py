from fastapi import APIRouter, BackgroundTasks, Depends, Query
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.core.deps import require_role
from app.modules.expenses.router import MONTH_PATTERN
from app.modules.expenses.schemas import MonthlySummary
from app.modules.reviews.schemas import ReviewRequest
from app.modules.reviews.service import mark, summary
from app.modules.users.models import User
from app.notifications.fcm import notify

router = APIRouter(prefix="/clients", tags=["Revisión mensual"])


@router.get("/{client_id}/summary", response_model=MonthlySummary)
def get_summary(client_id: int, month: str | None = Query(default=None, pattern=MONTH_PATTERN),
                user: User = Depends(require_role("contador")), db: Session = Depends(get_db)):
    return summary(db, client_id, month, user.id)


@router.post("/{client_id}/reviews", status_code=201)
def mark_review(client_id: int, payload: ReviewRequest, tasks: BackgroundTasks,
                user: User = Depends(require_role("contador")), db: Session = Depends(get_db)):
    review = mark(db, user.id, client_id, payload.month)
    tasks.add_task(notify, client_id, "Mes revisado", f"Tu contador revisó el mes {payload.month}.",
                   {"type": "month_reviewed", "month": payload.month})
    return {"month": review.month, "reviewed": True, "reviewed_at": review.reviewed_at}
