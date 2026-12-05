# Clinical safety

This prototype helps developers check identifier format, checksums and number ranges. It performs no patient lookup, identity matching or clinical decision-making. It does not log, store or transmit numbers. Not approved for live patient workflows. Do not put real patient identifiers in tests, examples, issues or logs.

The project maintainer is responsible for arranging an independent review. An integrating organisation remains responsible for patient matching and the clinical safety of its workflow.

| Hazard | Mitigation and evidence |
| --- | --- |
| A structurally valid number is treated as proof of identity, risking a wrong-patient match. | Use the approved matching workflow. A range match is not proof of issuance. See the [validation contract](spec/standard.md). |
| A CHI number is wrongly rejected or accepted, delaying a lookup or encouraging an incorrect correction. | Test the date and both CHI checksums against the [shared fixture](src/test/resources/conformance/README.md) and [PHS guidance](https://code.publichealthscotland.scot/phsmethods/articles/chi-operations.html). |

## Medical-device applicability

- Intended purpose: standalone identifier validation for software developers. No diagnostic, therapeutic or patient-matching claims.
- Preliminary assessment: no diagnostic or therapeutic purpose is apparent. This is not a regulatory determination and does not determine the status of an integrating product.
- Evidence: the [validation contract](spec/standard.md), [MHRA borderline guidance](https://www.gov.uk/guidance/borderline-products-how-to-tell-if-your-product-is-a-medical-device), [MHRA UK medical-device guidance](https://www.gov.uk/guidance/regulating-medical-devices-in-the-uk), and [NHS England DCB0129/DCB0160 guidance](https://digital.nhs.uk/services/clinical-safety/applicability-of-dcb-0129-and-dcb-0160/step-by-step-guidance).
- Decision and review: maintainer sign-off is pending; record the decision-maker, decision and date before recommending live use. Reassess if the purpose, claims, inputs, outputs, deployment or device integration changes.
