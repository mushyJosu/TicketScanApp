from calendar import monthrange
from datetime import date, datetime, timedelta, timezone
from decimal import Decimal

from fastapi import HTTPException, status

from app.modules.expenses.models import Expense
from app.modules.expenses.repository import ExpenseRepository
from app.modules.expenses.schemas import (
    CategoryTotal,
    ExpenseCreateRequest,
    ExpenseResponse,
    ExpenseUpdateRequest,
    MonthlySummary,
)

RECENT_EXPENSE_LIMIT = 5


def resolve_month(month: str | None) -> str:
    """Devuelve el mes solicitado o el mes actual en formato YYYY-MM."""
    if month is not None:
        return month
    now = datetime.now(timezone.utc)
    return f"{now.year:04d}-{now.month:02d}"


def month_bounds(month: str) -> tuple[date, date]:
    """Calcula el primer y el último día del mes para filtrar por rango."""
    year_str, month_str = month.split("-")
    year, month_num = int(year_str), int(month_str)
    if year == 0:
        raise HTTPException(status_code=422, detail="El año debe ser mayor que cero")
    return date(year, month_num, 1), date(year, month_num, monthrange(year, month_num)[1])


class ExpenseService:
    """Lógica de negocio de gastos."""

    def __init__(self, repository: ExpenseRepository) -> None:
        self.repository = repository

    def create_expense(self, user_id: int, payload: ExpenseCreateRequest) -> Expense:
        clean_desc = payload.description.strip() if payload.description else None
        return self.repository.create(
            user_id=user_id,
            amount=payload.amount,
            expense_date=payload.expense_date,
            category=payload.category,
            description=clean_desc or None,
        )

    def list_expenses(self, user_id: int, month: str | None) -> list[Expense]:
        target_month = resolve_month(month)
        start, end = month_bounds(target_month)
        return self.repository.list_by_user_and_range(user_id, start, end)

    def monthly_summary(self, user_id: int, month: str | None) -> MonthlySummary:
        target_month = resolve_month(month)
        start, end = month_bounds(target_month)
        categories = self.repository.totals_by_category(user_id, start, end)
        previous_total = Decimal("0.00")
        if start > date.min:
            previous_end = start - timedelta(days=1)
            previous_start = previous_end.replace(day=1)
            previous_categories = self.repository.totals_by_category(
                user_id, previous_start, previous_end,
            )
            previous_total = sum((total for _, total in previous_categories), previous_total)
        latest = self.repository.list_by_user_and_range(
            user_id, start, end, limit=RECENT_EXPENSE_LIMIT,
        )
        return MonthlySummary(
            month=target_month,
            total=sum((total for _, total in categories), Decimal("0.00")),
            previous_month_total=previous_total,
            by_category=[CategoryTotal(category=category, total=total) for category, total in categories],
            latest=[ExpenseResponse.model_validate(expense) for expense in latest],
        )

    def get_expense(self, user_id: int, expense_id: int) -> Expense:
        expense = self.repository.get_by_id_and_user(expense_id, user_id)
        if expense is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="Gasto no encontrado",
            )
        return expense

    def update_expense(
        self,
        user_id: int,
        expense_id: int,
        payload: ExpenseUpdateRequest,
    ) -> Expense:
        expense = self.get_expense(user_id, expense_id)
        clean_desc = payload.description.strip() if payload.description else None
        return self.repository.update(
            expense=expense,
            amount=payload.amount,
            expense_date=payload.expense_date,
            category=payload.category,
            description=clean_desc or None,
        )

    def delete_expense(self, user_id: int, expense_id: int) -> None:
        expense = self.get_expense(user_id, expense_id)
        self.repository.delete(expense)
