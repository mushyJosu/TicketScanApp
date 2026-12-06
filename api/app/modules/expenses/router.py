from fastapi import APIRouter, Depends, Query, Response, status
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.core.deps import require_role
from app.modules.expenses.repository import ExpenseRepository
from app.modules.expenses.schemas import (
    ExpenseCreateRequest,
    ExpenseResponse,
    ExpenseUpdateRequest,
    MonthlySummary,
)
from app.modules.expenses.service import ExpenseService
from app.modules.reviews.service import summary
from app.modules.users.models import User

router = APIRouter(prefix="/expenses", tags=["Expenses"])

MONTH_PATTERN = r"^[0-9]{4}-(0[1-9]|1[0-2])$"


def get_expense_service(db: Session = Depends(get_db)) -> ExpenseService:
    return ExpenseService(ExpenseRepository(db))


@router.post("", response_model=ExpenseResponse, status_code=status.HTTP_201_CREATED)
def create_expense(
    payload: ExpenseCreateRequest,
    current_user: User = Depends(require_role("cliente")),
    service: ExpenseService = Depends(get_expense_service),
) -> ExpenseResponse:
    """Registra un nuevo gasto para el cliente autenticado."""
    return service.create_expense(current_user.id, payload)


@router.get("", response_model=list[ExpenseResponse])
def list_expenses(
    month: str | None = Query(default=None, pattern=MONTH_PATTERN),
    current_user: User = Depends(require_role("cliente")),
    service: ExpenseService = Depends(get_expense_service),
) -> list[ExpenseResponse]:
    """Lista los gastos del mes (por defecto el mes actual) del cliente autenticado."""
    return service.list_expenses(current_user.id, month)


@router.get("/summary", response_model=MonthlySummary)
def monthly_summary(
    month: str | None = Query(default=None, pattern=MONTH_PATTERN),
    current_user: User = Depends(require_role("cliente")),
    db: Session = Depends(get_db),
) -> MonthlySummary:
    return summary(db, current_user.id, month)


@router.get("/{expense_id}", response_model=ExpenseResponse)
def get_expense(
    expense_id: int,
    current_user: User = Depends(require_role("cliente")),
    service: ExpenseService = Depends(get_expense_service),
) -> ExpenseResponse:
    """Obtiene un gasto propio por ID."""
    return service.get_expense(current_user.id, expense_id)


@router.put("/{expense_id}", response_model=ExpenseResponse)
def update_expense(
    expense_id: int,
    payload: ExpenseUpdateRequest,
    current_user: User = Depends(require_role("cliente")),
    service: ExpenseService = Depends(get_expense_service),
) -> ExpenseResponse:
    """Actualiza un gasto propio."""
    return service.update_expense(current_user.id, expense_id, payload)


@router.delete("/{expense_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_expense(
    expense_id: int,
    current_user: User = Depends(require_role("cliente")),
    service: ExpenseService = Depends(get_expense_service),
) -> Response:
    """Elimina un gasto propio."""
    service.delete_expense(current_user.id, expense_id)
    return Response(status_code=status.HTTP_204_NO_CONTENT)
