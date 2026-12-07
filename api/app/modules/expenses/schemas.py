import re
from datetime import date, datetime
from decimal import Decimal
from typing import Annotated, Literal

from pydantic import BaseModel, BeforeValidator, ConfigDict, Field, PlainSerializer

MONTH_PATTERN = r"^[0-9]{4}-(0[1-9]|1[0-2])$"

ExpenseCategory = Literal["comida", "super", "transporte", "otros"]

# Serializa montos NUMERIC(12,2) como cadena con 2 decimales exactos (nunca float).
MoneyDecimal = Annotated[
    Decimal,
    PlainSerializer(lambda v: f"{v:.2f}", return_type=str, when_used="json"),
]


def parse_amount(value: object) -> str:
    if not isinstance(value, str) or not re.fullmatch(r"[0-9]{1,10}\.[0-9]{2}", value):
        raise ValueError("El monto debe ser una cadena con dos decimales")
    return value


ExpenseAmount = Annotated[
    Decimal,
    Field(gt=0, max_digits=12, decimal_places=2),
    BeforeValidator(parse_amount, json_schema_input_type=str),
]


class ExpenseCreateRequest(BaseModel):
    amount: ExpenseAmount
    expense_date: date
    category: ExpenseCategory
    description: str | None = Field(default=None, max_length=255)


class ExpenseUpdateRequest(ExpenseCreateRequest):
    pass


class ExpenseResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    amount: MoneyDecimal
    expense_date: date
    category: str
    description: str | None
    created_at: datetime
    updated_at: datetime


class CategoryTotal(BaseModel):
    category: ExpenseCategory
    total: MoneyDecimal


class MonthlySummary(BaseModel):
    month: str
    total: MoneyDecimal
    previous_month_total: MoneyDecimal
    by_category: list[CategoryTotal]
    latest: list[ExpenseResponse]
    reviewed: bool = False
    reviewed_at: datetime | None = None
