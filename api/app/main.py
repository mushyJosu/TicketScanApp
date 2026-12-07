from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.core.database import Base, engine
from app.modules.auth.router import router as auth_router
from app.modules.contact.models import ContactMessage  # noqa: F401
from app.modules.contact.router import router as contact_router
from app.modules.devices.models import Device  # noqa: F401
from app.modules.devices.router import router as devices_router
from app.modules.expenses.models import Expense  # noqa: F401 (registra la tabla en Base.metadata)
from app.modules.expenses.router import router as expenses_router
from app.modules.links.models import Link  # noqa: F401
from app.modules.links.router import router as links_router
from app.modules.reviews.models import MonthReview  # noqa: F401
from app.modules.reviews.router import router as reviews_router
from app.modules.users.models import User  # noqa: F401 (registra la tabla en Base.metadata)
from app.modules.users.router import router as users_router


@asynccontextmanager
async def lifespan(_app: FastAPI):
    """Crea las tablas si aún no existen al iniciar la API."""
    Base.metadata.create_all(bind=engine)
    yield


app = FastAPI(
    title="TicketScanApp API",
    version="0.1.0",
    description="API REST para escaneo de tickets, gastos mensuales y revisión contable.",
    lifespan=lifespan,
)

app.include_router(auth_router)
app.include_router(users_router)
app.include_router(expenses_router)
app.include_router(reviews_router)
app.include_router(links_router)
app.include_router(devices_router)
app.include_router(contact_router)


@app.get("/health", tags=["Health"])
def health_check() -> dict[str, str]:
    """Endpoint público para verificar estado y despertar el servicio en Render."""
    return {"status": "ok"}
