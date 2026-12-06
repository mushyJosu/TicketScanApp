from datetime import date
from decimal import Decimal

from sqlalchemy.orm import Session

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
    ) -> list[Expense]:
        return (
            self.db.query(Expense)
            .filter(
                Expense.user_id == user_id,
                Expense.expense_date >= start_date,
                Expense.expense_date <= end_date,
            )
            .order_by(Expense.expense_date.desc(), Expense.id.desc())
            .all()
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
