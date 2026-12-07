from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.reviews.models import MonthReview


def latest_for_month(db: Session, client_id: int, month: str, accountant_id: int | None = None):
    query = select(MonthReview).where(MonthReview.client_id == client_id, MonthReview.month == month)
    if accountant_id is not None:
        query = query.where(MonthReview.accountant_id == accountant_id)
    return db.scalar(query.order_by(MonthReview.reviewed_at.desc()).limit(1))


def create(db: Session, accountant_id: int, client_id: int, month: str) -> MonthReview:
    review = MonthReview(accountant_id=accountant_id, client_id=client_id, month=month)
    db.add(review)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise
    return review
