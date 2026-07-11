# Kubernetes - FrameFlow Notification

Manifests Kubernetes próprios do projeto `frameflow-notification`.

## Recursos

| Arquivo | Recurso |
| --- | --- |
| `00-configmap.yaml` | Configurações de Kafka e SMTP |
| `01-deployment.yaml` | Deployment do serviço |

## Dependências Externas

O serviço depende da infraestrutura compartilhada em `Entrega 5/k8s`:

- Redpanda/Kafka
- Mailpit

## Aplicar

A partir da pasta `Entrega 5`:

```powershell
kubectl apply -f .\frameflow-notification\k8s
```

## Validar

```powershell
kubectl get pods -n frameflow -l app=frameflow-notification
kubectl logs -f deployment/frameflow-notification -n frameflow
```

Com port-forward ativo, os e-mails ficam em:

```text
http://localhost:30025
```