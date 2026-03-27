# BuildSmart – Fully Integrated Monolith

## Module Overview
| Module | Package | Author | Status |
|---|---|---|---|
| IAM (Auth, Users, Roles, Audit) | `com.buildsmart.iam` | Team Leader | Unchanged |
| Project Planning & Scheduling | `com.buildsmart.projectmanager` | Team Leader | Unchanged |
| Finance & Budget Control | `com.buildsmart.finance` | Team Leader | Unchanged |
| Common (Notifications, Exceptions, Utils) | `com.buildsmart.common` | Team Leader | IdGeneratorUtil extended |
| **Resource Allocation & Workforce** | `com.buildsmart.resource` | Friend | Integrated — String IDs |
| **Site Operations & Progress Tracking** | `com.buildsmart.siteops` | You | Integrated — Full logic |

---

## ID Format — All String-Based (consistent with team leader's pattern)
| Entity | Format | Example |
|---|---|---|
| Project | `CHEBSyyNNN` | `CHEBS25001` |
| Task | `[DEPT]BSNNN` | `SITBS001` |
| Budget | `BUDBS NNN` | `BUDBS001` |
| Expense | `EXPBSNNN` | `EXPBS001` |
| Payment | `PAYBSNNN` | `PAYBS001` |
| Notification | `NOTBSNNN` | `NOTBS001` |
| **Resource** | `RESBSNNN` | `RESBS001` |
| **Allocation** | `ALCBSNNN` | `ALCBS001` |
| **SiteLog** | `LOGBSNNN` | `LOGBS001` |
| **Issue** | `ISSBSNNN` | `ISSBS001` |

---

## API Endpoints

### Resources — `/api/v1/resources`
| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/resources` | Register Labor or Equipment resource |
| GET | `/api/v1/resources` | List all (`?type=Labor\|Equipment`) |
| GET | `/api/v1/resources/{resourceId}` | Get by ID (e.g. `RESBS001`) |
| GET | `/api/v1/resources/available` | Available resources (`?type=Labor`) |
| PATCH | `/api/v1/resources/{resourceId}/availability` | Manually update availability |

### Allocations — `/api/v1/allocations`
| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/allocations` | SE requests resource → creates Planned, notifies PM |
| GET | `/api/v1/allocations/{allocationId}` | Get by ID (e.g. `ALCBS001`) |
| GET | `/api/v1/allocations/project/{projectId}` | All allocations for a project |
| GET | `/api/v1/allocations/resource/{resourceId}` | All allocations for a resource |
| PUT | `/api/v1/allocations/{allocationId}/dates` | Update date window |
| PATCH | `/api/v1/allocations/{allocationId}/status` | PM approves/releases; SE cancels |

### Site Logs — `/api/v1/sitelogs`
| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/sitelogs` | Submit today's log → notifies PM |
| GET | `/api/v1/sitelogs/{logId}` | Get by ID (e.g. `LOGBS001`) |
| GET | `/api/v1/sitelogs?projectId=X` | List (`&from=2025-01-01&to=2025-03-31`) |
| GET | `/api/v1/sitelogs/by-date?projectId=X&date=Y` | Log for specific date |
| GET | `/api/v1/sitelogs/latest/{projectId}` | Most recent log |
| PATCH | `/api/v1/sitelogs/{logId}` | Update activities / progress |
| POST | `/api/v1/sitelogs/{logId}/review` | PM reviews the log |

### Issues — `/api/v1/issues`
| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/issues` | Report issue; CRITICAL auto-escalates |
| GET | `/api/v1/issues/{issueId}` | Get by ID (e.g. `ISSBS001`) |
| GET | `/api/v1/issues?projectId=X` | List (`&status=&severity=&reportedBy=`) |
| GET | `/api/v1/issues/by-log/{logId}` | Issues linked to a site log |
| PATCH | `/api/v1/issues/{issueId}` | Update status / assignee / resolution |

---

## Real-World Construction Workflow

```
1. Site Engineer submits SiteLog (today only, one per project per day)
   POST /api/v1/sitelogs
   { projectId:"CHEBS25001", logDate:"2025-03-25", progressPercent:35,
     activities:"Foundation poured on Block A", submittedBy:"SE-U001" }
   → PM notified automatically

2. SE realises more Labor is needed → requests resource
   POST /api/v1/allocations
   { projectId:"CHEBS25001", resourceId:"RESBS003",
     assignedDate:"2025-03-26", status:"Planned",
     requestNotes:"Need 5 masons for Block B foundation" }
   → Allocation ALCBS001 created (Planned)
   → PM notified: "Resource request needs your approval"

3. PM approves
   PATCH /api/v1/allocations/ALCBS001/status  { status:"Active" }
   → Resource availability auto → Allocated
   → SE notified: "Resource approved and Active"

4. SE reports a cracked beam — CRITICAL issue
   POST /api/v1/issues
   { projectId:"CHEBS25001", logId:"LOGBS001", severity:"CRITICAL",
     description:"Cracked beam on column C3", reportedBy:"SE-U001" }
   → Issue ISSBS001 created, status auto → ESCALATED
   → PM gets URGENT notification immediately

5. PM resolves issue
   PATCH /api/v1/issues/ISSBS001
   { status:"RESOLVED", resolutionNotes:"Beam replaced, structural sign-off done" }
   → SE notified: "Issue ISSBS001 resolved"

6. Work done, PM releases resource
   PATCH /api/v1/allocations/ALCBS001/status  { status:"Released" }
   → Resource availability auto → Available
   → SE notified: "Resource released"
```

---

## Business Rules Enforced

### SiteLog
- Today-only: back-dated and future-dated logs rejected
- One log per project per day (duplicate blocked with 409)
- Progress regression blocked: cannot drop below previous log's percent
- Reviewed logs cannot be re-reviewed

### Allocation
- Overlap prevention: same resource cannot have two Planned/Active allocations on overlapping dates
- Unavailable / Maintenance resources cannot be activated (clear error message)
- Allowed transitions: `Planned→Active`, `Planned→Cancelled`, `Active→Released`, `Active→Cancelled`
- Terminal states (Released, Cancelled) are immutable
- Resource availability auto-synced after every status change

### Issues
- CRITICAL severity → initial status auto-set to ESCALATED, PM notified immediately
- Severity is immutable after creation (audit trail)
- CLOSED issues cannot be modified
- Allowed transitions: `OPEN→IN_PROGRESS/ESCALATED/CLOSED`, `IN_PROGRESS→RESOLVED/ESCALATED/CLOSED`,
  `ESCALATED→IN_PROGRESS/RESOLVED/CLOSED`, `RESOLVED→CLOSED/IN_PROGRESS`

---

## Setup

1. Ensure MySQL is running, database `buildsmart` will be auto-created
2. Edit `src/main/resources/application.properties`:
   ```
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.mail.username=your_email@gmail.com
   spring.mail.password=your_app_password
   ```
3. Run: `./mvnw spring-boot:run`
4. Swagger: `http://localhost:8082/swagger-ui/index.html`

---

## Exception Response Format
```json
{
  "timestamp": "2025-03-25T10:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "A site log already exists for project CHEBS25001 on 2025-03-25. Use the update endpoint to amend it."
}
```
