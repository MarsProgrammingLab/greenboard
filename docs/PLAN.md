# Greenboard: plan

Requirements: see `REQUIREMENTS.md`. This plan covers M1 only; later milestones get their own section when they start.

## Problem

I maintain my own car and equipment. Today I keep notes in a mobile device that I use to track when maintenance on my car is due,
such as the mileage at each oil change, and work out what's due by reading back through them. It's easy to miss something or neglect what is
critical because nothing tells me when overdue work is serious enough that I should stop using the car. Greenboard keeps the maintenance for
each thing I maintain in one place. It tells me what's overdue, what's due next, and whether anything overdue means I shouldn't use it yet.

**Learning goal:**
Practice Spring Boot, SQL and testing on a system like the ones defense sustainment teams use.

**M1 is done when:**
My car and one task are still there after both containers are removed and started again, and every M1 requirement has a passing check.

### Decisions

| We chose                                                                           | Instead of           | Why                                                                                                                 | What it costs us                          | Change it if                                                |
| ---------------------------------------------------------------------------------- | -------------------- | ------------------------------------------------------------------------------------------------------------------- | ----------------------------------------- | ----------------------------------------------------------- |
| Me as the user                                                                     | A small repair crew  | I have real data on day one and can judge whether it helps                                                          | M3's two-person sign-off will feel staged | A real crew wants to use it                                 |
| Tell me whether overdue work means I shouldn't use an asset, as well as what's due | Only list what's due | It applies the rules for me instead of leaving me to judge a list                                                   | More rules to define and test             | The due list turns out to be all I look at                  |
| Done means the demo and every requirement checked                                  | The demo alone       | The demo only tries valid input. Checking every requirement also covers duplicates, blank fields and missing assets | More time before M1 is finished           | The checks take so long that they keep me from finishing M1 |

## Status codes

| Code | Use it when                                                       |
| ---- | ----------------------------------------------------------------- |
| 200  | You asked to see something, and here it is                        |
| 201  | Something new was saved                                           |
| 400  | The request itself is wrong                                       |
| 404  | The asset you named doesn't exist                                 |
| 409  | The request is fine, but it clashes with something already stored |

## Examples (M1)

| #   | Req            | Given                                                         | When                                                              | Then                                                                                                                  |
| --- | -------------- | ------------------------------------------------------------- | ----------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- |
| 1   | GB-101         | No assets                                                     | Register tag `CAR-01`, name `Daily driver`                        | 201. Returns the asset with those two values and a new ID. Viewing that ID returns the same asset                     |
| 2   | GB-102         | No assets                                                     | List all assets                                                   | 200 with an empty list                                                                                                |
| 3   | GB-105         | No assets                                                     | Register tag `CAR-01`, name is three spaces                       | 400. Names the field `name` and says it can't be blank. Listing assets still returns an empty list                    |
| 4   | GB-109, GB-112 | `CAR-01` exists                                               | Register tag `car-01`, name `Second car`                          | 409. Says the tag is already taken. Listing assets still shows only `CAR-01`                                          |
| 5   | GB-111         | No assets                                                     | Register with a blank tag and a blank name                        | 400. Says `tag` can't be blank and `name` can't be blank, in one response. Listing assets still returns an empty list |
| 6   | GB-101, GB-105 | No assets                                                     | Register a tag exactly 20 characters long, name `Mower`           | 201. Returns the asset with those two values and a new ID                                                             |
| 7   | GB-105, GB-111 | No assets                                                     | Register a tag 21 characters long, name `Mower`                   | 400. Says `tag` is over the 20-character limit. Listing assets still returns an empty list                            |
| 8   | GB-106         | No asset has ID 99                                            | View asset 99                                                     | 404. Says asset 99 does not exist                                                                                     |
| 9   | GB-103         | `CAR-01` exists with no tasks                                 | Add task `Inspect brakes`, critical, no notes                     | 201. Returns the task with its title, critical, no notes and a new ID. Listing `CAR-01`'s tasks shows that one task   |
| 10  | GB-105, GB-111 | `CAR-01` exists with no tasks                                 | Add task `Inspect brakes` without saying critical or routine      | 400. Says the task must be critical or routine. Listing `CAR-01`'s tasks still returns an empty list                  |
| 11  | GB-104         | `CAR-01` exists with no tasks                                 | List its tasks                                                    | 200 with an empty list                                                                                                |
| 12  | GB-104, GB-106 | No asset has ID 99                                            | List asset 99's tasks                                             | 404. Says asset 99 does not exist                                                                                     |
| 13  | GB-103, GB-106 | No asset has ID 99                                            | Add task `Inspect brakes`, critical, to asset 99                  | 404. Says asset 99 does not exist. No task is stored (checked in the database, because no M1 endpoint can show it)    |
| 14  | GB-108         | `CAR-01` exists with one critical task that has notes         | Remove both containers, start them again, list its tasks          | 200. Returns the same task, with the same ID, title, notes and critical or routine as before                          |
| 15  | GB-101         | No assets                                                     | Register tag `CAR-01` (a space on each side), name `Daily driver` | 201. Returns the asset with the tag `CAR-01`, spaces removed                                                          |
| 16  | GB-102         | `MOWER-01` was registered first, then `CAR-01`                | List all assets                                                   | 200. Returns `CAR-01`, then `MOWER-01`                                                                                |
| 17  | GB-104         | `CAR-01` has `Inspect brakes`, added first, then `Change oil` | List its tasks                                                    | 200. Returns `Inspect brakes`, then `Change oil`                                                                      |

### Decisions the examples forced

- Row 3: a name made only of spaces counts as missing.
- Row 15: spaces around a tag, name or title are removed before any other check, so `CAR-01` also counts as a duplicate of `CAR-01`. What's stored isn't exactly what was typed.
- Row 16: assets are listed by tag, A to Z, ignoring capitals. Tags sort as text, so `CAR-10` comes before `CAR-2`. Using `CAR-02` avoids that.
- Row 17: tasks are listed oldest first, like my notes. M2 may sort by due date instead.

## Out of scope

| Not in M1                                            | Why not now                                                                         | When we'll look again                                     |
| ---------------------------------------------------- | ----------------------------------------------------------------------------------- | --------------------------------------------------------- |
| Editing or deleting an asset                         | The first version runs sooner, and deleting raises a question about keeping history | M2 (deleting is GB-212; editing has no requirement yet)   |
| Working out whether an asset is ready to use         | M1 has no due dates or mileage to work it out from                                  | M2 (GB-201 to GB-206)                                     |
| Marking a task as done, or changing it               | Nothing in M1 acts on whether a task is finished, and it has to fit with sign-off   | M2, before GB-204 is built                                |
| A list of what's due next                            | It needs due dates and mileage                                                      | M2 (GB-213)                                               |
| Recording whether an asset is a vehicle or equipment | Nothing in M1 uses it                                                               | M2 (GB-211)                                               |
| Security scans on every push                         | M1 runs only on my machine                                                          | Start of M2 (GB-214)                                      |
| Logins, roles and a history of changes               | I'm the only user                                                                   | M3                                                        |
| A screen to use it from                              | The API can be tried from a browser page (GB-132)                                   | M6, the dashboard                                         |
| Reminders or notifications                           | They usually need an outside service, which GB-125 rules out                        | If I still miss maintenance once the due-next list exists |

## Slice plan

| Slice | What it adds                                         | Requirements                                          | Done when                                                                                      |
| ----- | ---------------------------------------------------- | ----------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| 1     | Register one asset and view it, stored in PostgreSQL | GB-101, GB-102 (view), GB-121, GB-126, GB-129, GB-131 | Row 1 passes as an automated test, on my machine and on a push                                 |
| 2     | List assets, and say when one doesn't exist          | GB-102 (list), GB-106, GB-107                         | Rows 2, 8 and 16 pass                                                                          |
| 3     | Reject bad input and duplicates                      | GB-105, GB-109, GB-111, GB-112, GB-122                | Rows 3, 4, 5, 6, 7 and 15 pass                                                                 |
| 4     | Add and list tasks                                   | GB-103, GB-104, GB-110, GB-122                        | Rows 9, 10, 11, 12, 13 and 17 pass                                                             |
| 5     | Run everything in containers                         | GB-108, GB-123, GB-124, GB-128, GB-130                | Row 14 passes, one command starts both containers, and the health report includes the database |
| 6     | Make it easy to inspect                              | GB-127, GB-132, GB-133                                | Every line of one request shares an ID, and the contract opens in a browser                    |

All slices: the contract for an endpoint is written before the endpoint (GB-120), and nothing calls an outside service (GB-125).

### Decisions

| We chose                              | Instead of             | Why                                                                                                         | What it costs us                           | Change it if                                    |
| ------------------------------------- | ---------------------- | ----------------------------------------------------------------------------------------------------------- | ------------------------------------------ | ----------------------------------------------- |
| Put the app in a container in slice 5 | Slice 1                | Running it from the editor is faster to change and debug. PostgreSQL still runs in a container from slice 1 | Packaging problems show up later           | Something works on my machine but not on a push |
| Design only what each slice needs     | Design all of M1 first | I start coding sooner, and each slice teaches me something about the next                                   | A later slice may change an earlier choice | Two slices in a row force a redesign            |

## Design notes

### Slice 1

- **Outside world:** requests from clients, and the database. Each gets its own class, so neither knows about the other's details.
- **Varies:** nothing yet.
- **Closed set of kinds:** none yet. Critical or routine arrives in slice 4 as an enum.
- **Who owns what:** the controller handles HTTP. The repository handles storage. No rules yet.

Data model:

```mermaid
erDiagram
    ASSET {
        bigint id PK "generated by the database"
        varchar(20) tag "required"
        varchar(100) name "required"
    }
```

API contract: `docs/openapi.yaml`

#### Decisions

| We chose                               | Instead of  | Why                                                                                                 | What it costs us                         | Change it if                   |
| -------------------------------------- | ----------- | --------------------------------------------------------------------------------------------------- | ---------------------------------------- | ------------------------------ |
| A generated number identifies an asset | The tag     | It never changes, so fixing a typo in a tag doesn't touch the asset's tasks                         | An extra column that means nothing to me | Unlikely to change             |
| No service class until slice 3         | Add one now | Slice 1 has no rules, so it would only pass calls along. Waiting lets me see what problem it solves | Moving a few lines in slice 3            | A rule turns up before slice 3 |

## Debugging practice

- I find my own bugs first: what I expected, what I got, one guess at a time. After 30 minutes with no new idea, I ask, and I send what I've ruled out.
- After each slice's rows pass, there's one bug drill: a bug is planted on a separate branch, and I get only the symptom.
- A slice is finished when its rows pass, its drill is solved, and a test catches the drill's bug.

### Bug log

| Slice | Symptom                                                                   | Cause                                                                                                                                     | How I found it                                                                 | What would have caught it sooner                                               |
| ----- | ------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ | ------------------------------------------------------------------------------ |
| 1     | `git status` listed `target/` and `.vscode/`, which should be ignored     | `.gitignore`, `.gitattributes` and `.mvn` are hidden files, so they were left behind when I moved the project                             | Noticed there was no `.gitignore` in the root                                  | Showing hidden files in Finder before moving anything                          |
| 1     | Compose rejected the file: `environment.ports` must be a simple value     | `ports` and `volumes` were indented too far, so they were inside `environment`                                                            | Read the error as an address, one dot at a time                                | Running `docker compose config` before `up`                                    |
| 1     | The database container couldn't start: port 5432 was already in use       | A PostgreSQL installed on my Mac was using it, running as a different user, `postgres`                                                    | `docker ps` and `lsof` showed nothing. Looking again across all users found it | Using `sudo` with `lsof` the first time. Without it, only my own programs show |
| 1     | Password authentication failed for my user, though the password was right | The URL still said 5432, so the app reached the PostgreSQL installed on my Mac, which has no such login. Greenboard's database is on 5433 | Compared the port in the URL with the left side of `ports` in `compose.yaml`   | Searching the project for `5432` when I changed the port                       |

## Open questions

- GB-204 (M2) clears an overdue task when it's signed off, but sign-off doesn't arrive until M3. How does a task get cleared in M2? Decide at the start of M2.
