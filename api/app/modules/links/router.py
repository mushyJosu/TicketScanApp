from fastapi import APIRouter, BackgroundTasks, Depends, Response
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.core.deps import require_role
from app.modules.links import repository, service
from app.modules.links.schemas import InvitationRequest, LinkResponse
from app.modules.users.models import User
from app.notifications.fcm import notify

router = APIRouter(prefix="/links", tags=["Vínculos"])


@router.post("/invitations", response_model=LinkResponse, status_code=201)
def invite(payload: InvitationRequest, tasks: BackgroundTasks, user: User = Depends(require_role("contador")),
           db: Session = Depends(get_db)):
    link, client = service.invite(db, user.id, payload.client_email)
    tasks.add_task(notify, client.id, "Invitación de contador", f"{user.name} te envió una invitación.",
                   {"type": "invitation_received"})
    return service.response(link, client)


@router.get("/invitations/pending", response_model=list[LinkResponse])
def pending(user: User = Depends(require_role("cliente")), db: Session = Depends(get_db)):
    return [service.response(link, accountant) for link, accountant in repository.pending(db, user.id)]


@router.post("/invitations/{link_id}/accept")
def accept(link_id: int, user: User = Depends(require_role("cliente")), db: Session = Depends(get_db)):
    return {"status": service.transition(db, link_id, user.id, "pending", "active").status}


@router.post("/invitations/{link_id}/reject")
def reject(link_id: int, user: User = Depends(require_role("cliente")), db: Session = Depends(get_db)):
    return {"status": service.transition(db, link_id, user.id, "pending", "rejected").status}


@router.get("/clients", response_model=list[LinkResponse])
def clients(user: User = Depends(require_role("contador")), db: Session = Depends(get_db)):
    return [LinkResponse(id=client.id, name=client.name, email=client.email, status=link.status)
            for link, client in repository.active(db, user.id)]


@router.get("/accountants", response_model=list[LinkResponse])
def accountants(user: User = Depends(require_role("cliente")), db: Session = Depends(get_db)):
    return [service.response(link, accountant) for link, accountant in repository.accountants(db, user.id)]


@router.delete("/{link_id}", status_code=204)
def revoke(link_id: int, user: User = Depends(require_role("cliente")), db: Session = Depends(get_db)):
    service.transition(db, link_id, user.id, "active", "revoked")
    return Response(status_code=204)
