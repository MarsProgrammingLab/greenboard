# Greenboard: requirements

Issued by: Program Office
Baseline: 1.0 for M1 (2026-12-25). Every M1 requirement has been reviewed and agreed; the reasons are under "Why we chose these". M2 to M5 are still drafts, reviewed when each milestone starts.

Greenboard tracks the maintenance of vehicles and equipment and reports whether each one is ready to use.

How to read this:

- "Shall" marks something that will be checked. Each requirement has one ID, and the ID never changes or gets reused.
- The requirements say what the system does, not how. Where a detail is missing, choose and record the choice in `PLAN.md`, or ask the program office.
- Expect at least one change to this baseline partway through. Changes arrive as a new baseline number.

## Terms

| Term                                    | Meaning                                                           |
| --------------------------------------- | ----------------------------------------------------------------- |
| Asset                                   | A vehicle or a piece of equipment that gets maintained            |
| Asset tag                               | The short label people use for an asset, such as one on a sticker |
| Maintenance task                        | One piece of work on one asset                                    |
| Critical task                           | A task that makes the asset unsafe or unusable if it isn't done   |
| Fully / partially / not mission capable | Ready / usable with work outstanding / grounded                   |

## M1: Walking skeleton

What the system does:

| ID     | Requirement                                                                                                                                                                                                              |
| ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| GB-101 | The system shall let a client register an asset with an asset tag and a name.                                                                                                                                            |
| GB-102 | The system shall let a client view one asset, and list all assets.                                                                                                                                                       |
| GB-103 | The system shall let a client add a maintenance task to an existing asset, with a title, optional notes, and whether it is critical or routine.                                                                          |
| GB-104 | The system shall let a client list the maintenance tasks of an asset.                                                                                                                                                    |
| GB-105 | The system shall reject invalid input and store nothing from it. Input is invalid when a required field is missing or blank, a value is not one of the allowed choices, or a field is over its limit (see Field limits). |
| GB-106 | The system shall tell the client when a requested asset does not exist, in a way that can be told apart from invalid input.                                                                                              |
| GB-107 | All errors shall be returned in one consistent format.                                                                                                                                                                   |
| GB-108 | Assets and tasks shall still be there after the application and its database are stopped, their containers are removed, and both are started again.                                                                      |
| GB-109 | No two assets shall have the same asset tag, ignoring capitals: `CAR-01` and `car-01` are the same tag. (Split from GB-101)                                                                                              |
| GB-110 | Each task shall belong to exactly one asset. (Split from GB-103)                                                                                                                                                         |
| GB-111 | When input is invalid, the system shall report every field that is wrong, and why, in one response. (Split from GB-105)                                                                                                  |
| GB-112 | The system shall report a duplicate asset tag as a clash with stored data, in a way that can be told apart from invalid input and from an asset that does not exist.                                                     |

Field limits:

| Field               | Required | Longest allowed       |
| ------------------- | -------- | --------------------- |
| Asset tag           | Yes      | 20 characters         |
| Asset name          | Yes      | 100 characters        |
| Task title          | Yes      | 200 characters        |
| Task notes          | No       | 2,000 characters      |
| Critical or routine | Yes      | One of the two values |

How it is built and run:

| ID     | Requirement                                                                                                               |
| ------ | ------------------------------------------------------------------------------------------------------------------------- |
| GB-120 | The API shall be described by an OpenAPI contract, written before the endpoints.                                          |
| GB-121 | Data shall be stored in PostgreSQL.                                                                                       |
| GB-122 | Uniqueness, required values and the link from task to asset shall be enforced by the database as well as the application. |
| GB-123 | The database connection pool size shall be set explicitly, with the reason recorded.                                      |
| GB-124 | The application and its database shall start in containers with one command.                                              |
| GB-125 | The running system shall make no calls to outside services.                                                               |
| GB-126 | Every push shall build the code and run the tests.                                                                        |
| GB-127 | Every log line shall be structured: made of named fields that a program can read.                                         |
| GB-128 | The system shall report its health, including whether it can reach the database.                                          |
| GB-129 | In development, the SQL the application runs shall be visible in the logs.                                                |
| GB-130 | The application image shall contain a Java runtime, not the full JDK. (Split from GB-124)                                 |
| GB-131 | Every schema change shall be a versioned migration in hand-written SQL. (Split from GB-121)                               |
| GB-132 | The API contract shall be viewable in a browser. (Split from GB-120)                                                      |
| GB-133 | Every log line written while handling a request shall carry that request's ID. (Split from GB-127)                        |

### Why we chose these

What the system does:

| ID     | We chose                                       | Instead of                          | Why                                                                                                          | What it costs us                                                                                                  | Change it if                                                    |
| ------ | ---------------------------------------------- | ----------------------------------- | ------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------- |
| GB-101 | A tag and a name                               | A name only                         | The tag stays the same when an asset is renamed, and M4's imported records need something stable to match on | One more field to fill in                                                                                         | Nothing ever needs to refer to an asset from outside Greenboard |
| GB-101 | Leave the type (vehicle or equipment) until M2 | Store it now                        | Nothing in M1 uses it                                                                                        | A small database change in M2                                                                                     | An M1 feature needs it                                          |
| GB-102 | View and list only                             | Edit and delete in M1 as well       | The first version runs sooner, and deleting raises a question about history that belongs with M2 and M3      | A typo stays until M2, unless it's fixed directly in the database                                                 | Typos turn out to be frequent                                   |
| GB-103 | Optional notes                                 | A title only                        | I already write notes about my car, such as mileage and when the next oil change is due                      | One more field, and Greenboard can't calculate from free text. M2 needs separate fields for mileage and due dates | I stop using the notes once M2 has those fields                 |
| GB-103 | Record critical or routine now                 | Leave it until M2                   | I know how serious a task is when I write it. Adding it later means judging every old task again             | A field that M1 stores but doesn't act on                                                                         | The status rules stop depending on it                           |
| GB-104 | List tasks one asset at a time                 | One list of every task              | The question is always about a particular asset                                                              | No view across assets until M2                                                                                    | I need to see everything at once before M2                      |
| GB-105 | Required fields plus maximum lengths           | Required fields only                | A pasting accident can't be stored                                                                           | More rules and tests, and the limits are judgment calls                                                           | A real value gets rejected                                      |
| GB-106 | A separate error for "doesn't exist"           | One general error                   | A bad request and a missing asset need different fixes                                                       | One more kind of error to build and test                                                                          | Unlikely to change                                              |
| GB-107 | One format for every error                     | A format per endpoint               | A client only has to handle errors once                                                                      | The format must fit every kind of error                                                                           | Unlikely to change                                              |
| GB-108 | Data survives removing the containers          | Data survives a restart only        | Rebuilding a container is routine and must not erase anything                                                | Storage outside the container has to be set up and looked after                                                   | The data moves to a hosted database                             |
| GB-109 | Tags ignore capitals                           | `CAR-01` and `car-01` are different | A person reading a sticker sees one tag, and it prevents accidental duplicates                               | The application and the database must both ignore capitals                                                        | Tags come from a system where capitals matter                   |
| GB-110 | A task belongs to one asset                    | A task shared by several assets     | Work can be finished on one asset and still be open on another                                               | The same job on three assets is entered three times                                                               | Repeating entries becomes a real chore                          |
| GB-111 | Report every wrong field at once               | Report the first one                | Everything can be fixed in one go                                                                            | The error format has to hold a list                                                                               | Unlikely to change                                              |
| GB-112 | A duplicate is its own kind of error           | Treat it as invalid input           | The request is well formed; it clashes with something stored                                                 | A third kind of error to define and test                                                                          | Clients turn out to treat both the same way                     |

How it is built and run:

| ID     | We chose                                                               | Instead of                          | Why                                                                                                                                                                                      | What it costs us                                        | Change it if                                       |
| ------ | ---------------------------------------------------------------------- | ----------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------- | -------------------------------------------------- |
| GB-120 | Write the contract first                                               | Generate it from the code           | The API gets designed on purpose, before the code shapes it                                                                                                                              | The contract and the code must be kept in step          | They keep drifting apart                           |
| GB-121 | PostgreSQL                                                             | A small embedded database           | Learning goal: it's common in the jobs I want. One user doesn't need it                                                                                                                  | More setup                                              | Greenboard had to run with nothing to install      |
| GB-122 | Rules in the application and the database                              | The application only                | Two requests at the same moment can both pass the application's check, and anything that writes to the database directly skips it. The application's check gives the clear error message | Each rule is written twice                              | Unlikely to change                                 |
| GB-123 | Set the connection pool size ourselves                                 | Keep the default                    | Learning goal: to be able to explain the number                                                                                                                                          | A setting to maintain                                   | Measurements show a different number is better     |
| GB-124 | Containers, started with one command                                   | Install and start each part by hand | Anyone can run it, the same way every time                                                                                                                                               | Docker has to be installed and understood               | Unlikely to change                                 |
| GB-125 | No calls to outside services                                           | Allow hosted services               | Many defense systems run on closed networks                                                                                                                                              | Anything we need must run alongside Greenboard          | A feature is only possible with an outside service |
| GB-126 | Build and tests from the first push, security scans at the start of M2 | Everything in M1                    | The first working version comes sooner. M1 runs only on my machine, and any vulnerability will be fixed before it reaches production                                                     | A vulnerable library could go unnoticed until M2        | M1 is going to run anywhere other than my machine  |
| GB-127 | Structured log lines                                                   | Plain sentences                     | Logs can be searched and filtered by field                                                                                                                                               | Harder to read by eye                                   | Unlikely to change                                 |
| GB-128 | A health report that includes the database                             | No health report                    | It shows which part is down                                                                                                                                                              | One more thing exposed and tested                       | Unlikely to change                                 |
| GB-129 | Show the SQL during development                                        | Keep it hidden                      | Learning goal: to see what Spring does for us                                                                                                                                            | Noisier logs                                            | The noise hides real problems                      |
| GB-130 | An image with only the Java runtime                                    | An image with the full JDK          | Smaller, with fewer things in it that could be vulnerable                                                                                                                                | A two-stage build, and fewer tools inside for debugging | We need JDK tools inside the running container     |
| GB-131 | Hand-written, versioned SQL migrations                                 | Let the framework create the tables | Learning goal, and every change to the database is recorded and repeatable                                                                                                               | More to write by hand                                   | Unlikely to change                                 |
| GB-132 | Contract viewable in a browser                                         | A file only                         | Endpoints can be read and tried without other tools                                                                                                                                      | One more library                                        | Unlikely to change                                 |
| GB-133 | A request ID on every line of a request                                | Lines with no shared ID             | One request can be followed even when several are mixed together                                                                                                                         | Every request needs an ID created and attached          | Unlikely to change                                 |

## M2: Readiness rules

| ID     | Requirement                                                                                                                                                        |
| ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| GB-201 | The system shall schedule a task by date, by usage (miles or engine hours), or both.                                                                               |
| GB-202 | The system shall let a client record an asset's current usage reading.                                                                                             |
| GB-203 | The system shall compute each asset's status as fully, partially or not mission capable. No client shall be able to set the status directly.                       |
| GB-204 | An overdue critical task shall make its asset not mission capable until the task is signed off.                                                                    |
| GB-205 | An asset with overdue routine tasks and no overdue critical task shall be partially mission capable.                                                               |
| GB-206 | The system shall state which tasks caused a status other than fully mission capable.                                                                               |
| GB-207 | The asset list shall be paginated, sortable, and filterable by status.                                                                                             |
| GB-208 | The system shall report which assets are grounded, and by which overdue task.                                                                                      |
| GB-209 | A nightly job shall recompute every asset's status. Rerunning it shall be safe, and every run shall be recorded.                                                   |
| GB-210 | The job's successes, failures and duration shall be available as metrics on a dashboard, with an alert when a run fails.                                           |
| GB-211 | The system shall record whether an asset is a vehicle or equipment. (Deferred from GB-101)                                                                         |
| GB-212 | The system shall let a client remove an asset. Open: what happens to its tasks and history?                                                                        |
| GB-213 | The system shall list the tasks that are due next, soonest first.                                                                                                  |
| GB-214 | Every push shall scan dependencies and the container image for known vulnerabilities, and the build shall fail when a serious one is found. (Deferred from GB-126) |

## M3: Roles and sign-off

| ID     | Requirement                                                                                                                        |
| ------ | ---------------------------------------------------------------------------------------------------------------------------------- |
| GB-301 | Only signed-in users shall use the system. Each user is a technician, an inspector, or both.                                       |
| GB-302 | A technician shall be able to record completed work on a task.                                                                     |
| GB-303 | A task shall count as signed off only after an inspector approves the work.                                                        |
| GB-304 | No one shall approve their own work.                                                                                               |
| GB-305 | Every change to an asset or task shall be recorded in an audit log: who, what and when. Entries shall never be changed or deleted. |
| GB-306 | The system shall report who changed what between two dates.                                                                        |

## M4: Parts and XML import

| ID     | Requirement                                                                                       |
| ------ | ------------------------------------------------------------------------------------------------- |
| GB-401 | The system shall track parts, with the quantity in stock and a reorder point for each.            |
| GB-402 | A task shall not close if a part it needs is out of stock.                                        |
| GB-403 | The system shall list the parts at or below their reorder point.                                  |
| GB-404 | The system shall import maintenance records from XML, transforming them with XSLT.                |
| GB-405 | A bad record shall be rejected with a reason, without stopping the good records in the same file. |

## M5: Condition-based maintenance and deployment

| ID     | Requirement                                                                                             |
| ------ | ------------------------------------------------------------------------------------------------------- |
| GB-501 | The system shall import trouble codes exported from an OBD-II scanner.                                  |
| GB-502 | The system shall import datalogs exported from an Accessport.                                           |
| GB-503 | An active critical trouble code shall make the vehicle not mission capable and open a maintenance task. |
| GB-504 | A worsening trend in the datalogs, such as rising timing corrections, shall raise a warning.            |
| GB-505 | The system shall run on Linux in containers, with a software bill of materials for each release.        |
| GB-506 | Every requirement ID in this document shall trace to at least one passing test or recorded check.       |

## Not planned yet

The React dashboard (M6), the AI question-answering milestone and the AWS deployment. Their requirements will be issued if and when they start.
