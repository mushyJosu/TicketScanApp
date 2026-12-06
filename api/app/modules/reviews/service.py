from fastapi import HTTPException
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.expenses.repository import ExpenseRepository
from app.modules.expenses.service import ExpenseService, month_bounds
from app.modules.links.service import require_active_link
from app.modules.reviews.models import MonthReview
from app.modules.reviews.repository import latest_for_month


def summary(db: Session, client: int, month: str | None, accountant: int | None = None):
    if accountant is not None:
        require_active_link(db, accountant, client)
    overview = ExpenseService(ExpenseRepository(db)).monthly_summary(client, month)
    review = latest_for_month(db, client, overview.month, accountant)
    return overview.model_copy(update={"reviewed": review is not None,
                                       "reviewed_at": review.reviewed_at if review else None})


def mark(db: Session, accountant: int, client: int, month: str):
    require_active_link(db, accountant, client)
    month_bounds(month)
    review = MonthReview(accountant_id=accountant, client_id=client, month=month)
    db.add(review)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise HTTPException(409, "Ya revisaste este mes") from None
    return review
