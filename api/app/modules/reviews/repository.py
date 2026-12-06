from sqlalchemy import select
from sqlalchemy.orm import Session

from app.modules.reviews.models import MonthReview


def latest_for_month(db: Session, client_id: int, month: str, accountant_id: int | None = None):
    query = select(MonthReview).where(MonthReview.client_id == client_id, MonthReview.month == month)
    if accountant_id is not None:
        query = query.where(MonthReview.accountant_id == accountant_id)
    return db.scalar(query.order_by(MonthReview.reviewed_at.desc()).limit(1))
