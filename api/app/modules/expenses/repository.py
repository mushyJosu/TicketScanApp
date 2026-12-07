from datetime import date
from decimal import Decimal

from sqlalchemy import func
from sqlalchemy.orm import Query, Session

from app.modules.expenses.models import Expense


class ExpenseRepository:
    """Acceso a datos de gastos en PostgreSQL."""

    def __init__(self, db: Session) -> None:
        self.db = db

    def create(
        self,
        user_id: int,
        amount: Decimal,
        expense_date: date,
        category: str,
        description: str | None,
    ) -> Expense:
        expense = Expense(
            user_id=user_id,
            amount=amount,
            expense_date=expense_date,
            category=category,
            description=description,
        )
        self.db.add(expense)
        self.db.commit()
        self.db.refresh(expense)
        return expense

    def get_by_id_and_user(self, expense_id: int, user_id: int) -> Expense | None:
        return (
            self.db.query(Expense)
            .filter(Expense.id == expense_id, Expense.user_id == user_id)
            .first()
        )

    def list_by_user_and_range(
        self,
        user_id: int,
        start_date: date,
        end_date: date,
        limit: int | None = None,
    ) -> list[Expense]:
        return (
            self._in_range(user_id, start_date, end_date)
            .order_by(Expense.expense_date.desc(), Expense.id.desc())
            .limit(limit)
            .all()
        )

    def totals_by_category(
        self, user_id: int, start_date: date, end_date: date,
    ) -> list[tuple[str, Decimal]]:
        rows = (
            self._in_range(user_id, start_date, end_date)
            .with_entities(Expense.category, func.sum(Expense.amount))
            .group_by(Expense.category)
            .order_by(Expense.category)
        )
        return [(category, total) for category, total in rows]

    def _in_range(self, user_id: int, start_date: date, end_date: date) -> Query[Expense]:
        return self.db.query(Expense).filter(
            Expense.user_id == user_id,
            Expense.expense_date.between(start_date, end_date),
        )

    def update(
        self,
        expense: Expense,
        amount: Decimal,
        expense_date: date,
        category: str,
        description: str | None,
    ) -> Expense:
        expense.amount = amount
        expense.expense_date = expense_date
        expense.category = category
        expense.description = description
        self.db.commit()
        self.db.refresh(expense)
        return expense

    def delete(self, expense: Expense) -> None:
        self.db.delete(expense)
        self.db.commit()
