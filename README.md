# FrameFlow Notification

Microsserviço responsável por notificar o usuário quando ocorre falha no processamento de um vídeo. Ele consome eventos Kafka, monta o e-mail e envia a mensagem via SMTP.

## Responsabilidades

- Consumir eventos do tópico `frameflow.notification.requested`.
- Deserializar o contrato `ProcessingFailedEvent`.
- Montar assunto e corpo do e-mail.
- Enviar e-mail via SMTP.
- Fazer retry em falhas transitórias.
- Enviar mensagens não processadas para DLT.
- Manter o worker desacoplado de provedores de e-mail.

O serviço não processa vídeos, não consulta banco e não expõe endpoints de negócio.

## Arquitetura

```mermaid
flowchart LR
    Worker["frameflow-worker"] --> Events[["frameflow.notification.requested"]]
    Events --> Notification["frameflow-notification"]
    Notification --> Mailpit["Mailpit local"]
    Events -. falha após retries .-> DLT[["frameflow.notification.requested.DLT"]]
```

## Contrato Kafka Consumido

Tópico: `frameflow.notification.requested`

```json
{
  "eventId": "fca19569-3437-4011-a2d6-2a539617be91",
  "eventType": "VIDEO_PROCESSING_FAILED",
  "videoJobId": "06cbf2f1-1632-4867-ac45-0cba745f9483",
  "userId": "77b16212-72a3-463c-bac1-2db94a1677ee",
  "recipientEmail": "usuario@frameflow.local",
  "filename": "apresentacao.mp4",
  "reason": "Falha ao executar o FFmpeg",
  "occurredAt": "2026-07-08T22:00:00-03:00"
}
```

## Mailpit

No ambiente local, o serviço usa Mailpit como servidor SMTP de testes.

| Recurso | Docker Compose | Kubernetes |
| --- | --- | --- |
| Interface web | http://localhost:8025 | http://localhost:30025 |
| SMTP interno | `mailpit:1025` | `mailpit:1025` |

O Mailpit captura os e-mails localmente e não envia mensagens para a internet.

## Configuração

| Variável | Finalidade |
| --- | --- |
| `SERVER_PORT` | Porta interna do Actuator |
| `KAFKA_BOOTSTRAP_SERVERS` | Brokers Kafka |
| `NOTIFICATION_TOPIC` | Tópico consumido |
| `NOTIFICATION_CONSUMER_GROUP_ID` | Grupo de consumo |
| `MAIL_HOST` | Host SMTP |
| `MAIL_PORT` | Porta SMTP |
| `MAIL_FROM` | Remetente |

## Kubernetes Próprio

Os manifests do serviço ficam em:

```text
frameflow-notification/k8s
```

| Arquivo | Recurso |
| --- | --- |
| `00-configmap.yaml` | Variáveis de Kafka e SMTP |
| `01-deployment.yaml` | Deployment do serviço |

Aplicar somente este serviço, considerando que a infra já está aplicada:

```powershell
kubectl apply -f .\frameflow-notification\k8s
```

Validar:

```powershell
kubectl get pods -n frameflow -l app=frameflow-notification
kubectl logs -f deployment/frameflow-notification -n frameflow
```

## Teste Funcional

1. Envie um vídeo válido com nome começando por `ERRO_`.
2. Aguarde o job ficar com status `FAILED`.
3. Abra o Mailpit.
4. Verifique destinatário, assunto, motivo e identificador do job.

## Execução Local

Solução completa:

```powershell
docker compose up --build -d
```

Somente o serviço:

```powershell
mvn clean package
mvn spring-boot:run
```

A execução isolada exige Kafka e SMTP disponíveis.

## Testes

```powershell
mvn test
```

## Observabilidade

- `GET /actuator/health`
- `GET /actuator/info`
- Logs de consumo Kafka.
- DLT para mensagens não entregues.

## Evoluções Recomendadas

- Habilitar SMTP com TLS/autenticação em produção.
- Usar templates HTML responsivos.
- Persistir idempotência por `eventId`.
- Criar rotina de reprocessamento de DLT.
- Adicionar métricas e alertas de falha de envio.