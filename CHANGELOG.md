# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.7.0] - 2026-12-02

### Added
- Fleet Management: the status report of a fleet, with the operational status of each vehicle, the causes that block it, its open incidents and its expired or expiring documents.
- Incident Management: the status history of an incident, telling who changed it and when.
- A supervisor or an administrator lists the status history of a vehicle, most recent first: each change tells the status before and after it and whether it came from an inspection, a reevaluation or the lifting of a block, with its reason.

### Changed
- An incident is resolved only after it was reviewed, and a status change it does not allow is refused with its reason.
- The incidents of a vehicle are listed from the latest report to the oldest one, so they read as its incident history.

## [0.6.0] - 2026-12-02

### Added
- Evaluation: a supervisor or an administrator reevaluates a vehicle with the current rules once the corrective action of its incident is completed, and the result is kept as a new evaluation of the same inspection.
- Subscriptions: the administrator pays the first month of the Premium plan with a card through Stripe, in test mode, before the company is subscribed. The platform checks with Stripe that the payment succeeded for that plan and number of vehicles, and each payment subscribes the company once. The free plan is still subscribed without paying.

## [0.5.0] - 2026-12-01

### Changed
- Resources are named as short plural nouns within three levels: the operational statuses, authorizations, block lifts and evaluations of a vehicle, the observations and evidences of an inspection, and the files and expiring list of vehicle documents.
- The status of an incident and of a repair is changed through a single update, and the evidence of a corrective action is uploaded through a simpler endpoint.

### Fixed
- Incidents and repairs reject changes that break their lifecycle, with messages in English and Spanish.
- Fleet Management shows the operational status that Evaluation gives to a vehicle, also after its block is lifted, so a vehicle that is not enabled cannot be assigned to a driver.

### Added
- Fleet Management: the drivers of the company and the assignment of a vehicle to a driver, who can read the vehicle assigned to them.
- The inspections of a vehicle can be narrowed to a period, and each one tells how many of its items were conforming, observed and failed.
- A supervisor or an administrator sees the operational status that the evaluation of each inspection gave to the vehicle.
- Subscriptions: the catalog of plans (Free, Premium and Enterprise), the subscription of the company to a plan by its administrator, its current subscription and its cancellation. The Enterprise plan is agreed with sales.
- Plans are priced per vehicle and per month: Free covers up to 5 vehicles at no cost, Premium up to 50 at S/ 15 each, and Enterprise is agreed with sales. A subscription records the vehicles it covers and its monthly total.

## [0.3.0] - 2026-11-08

### Added
- Files are kept in a private Azure Blob Storage container shared by every context, with links to read them valid for one hour.
- The evidence of a corrective action and the scanned file of a vehicle document are attached as JPEG, PNG or PDF files.
- Incidents name the users who report them, perform their corrective actions and write their follow-ups, through a facade of Identity and Access.
- Four incident types in the demo data.

### Fixed
- Editing a vehicle document keeps its attached file.
- Invalid changes of status of an incident or a repair answer 409 instead of failing.

## [0.2.0] - 2026-11-08

### Added
- Spring Boot platform on PostgreSQL with the shared kernel: the `Result` pattern, domain events, the snake case and plural table naming strategy, and errors as RFC 9457 problem details in English and Spanish.
- Identity and Access: sign-in with JWT, the first administrator registered at startup, and the user accounts of the company with their roles.
- Fleet Management: the company, its fleets and vehicles.
- Vehicle Documentation: document types, the documents of each vehicle and their daily validity.
- Pre-Operational Inspection: the item catalog and the inspection of a vehicle, with its results, observations and photos kept in a private Azure Blob Storage container.
- Evaluation and Authorization: evaluation rules, the evaluation of a completed inspection, the operational authorization of each vehicle and the lifting of a block by a supervisor.
- Incident Management: incidents with their corrective actions, repairs and follow-ups.
- `db/demo-data.sql` with the demo company, its vehicles, the document types, the inspection items and the evaluation rules.

## [0.1.0] - 2026-10-08

### Added
- OpenAPI contract with the shared components, Identity and Access, the active vehicle assignment of the driver, and Pre-Operational Inspection with its item catalog grouped by vehicle system.

[Unreleased]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.7.0...HEAD
[0.7.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.6.0...v0.7.0
[0.6.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.3.0...v0.5.0
[0.3.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/1ASI0729-2620-16692-BitMeisters/fleet-safe-web-services/releases/tag/v0.1.0
