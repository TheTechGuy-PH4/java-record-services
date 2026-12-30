# Audit findings

| Original issue | Consequence | Maintained correction |
|---|---|---|
| `contains(newRecord)` relied on identity equality | Duplicate IDs could be inserted | Private maps keyed by immutable ID; explicit duplicate tests |
| A separate mutable count tracked collection size | Two sources of truth could drift | Size is derived from the map |
| Phone validation checked only the maximum length | Short and nondigit strings were accepted | Exactly ten ASCII digits |
| `Date` references were stored and returned directly | External mutation bypassed date validation | Defensive copies in both directions |
| Deprecated `Date(year,month,day)` examples | The year offset could create dates in the 3900s rather than the intended year | `Instant`, explicit UTC clocks and deterministic boundaries |
| Current-time checks were implicit in tests | Tests were tied to wall-clock execution | Injectable `Clock` and fixed-time tests |
| JUnit 4 and 5 mixed without a single clear execution contract | Test discovery and coverage of historical tests were unclear | One JUnit Jupiter dependency and explicit Surefire provider path |
| Service tests often checked booleans/counts only | Incorrect stored updates could pass | Verify stored field values, failures, duplicates and returned-object isolation |
| Demo fixtures resembled personal contact details | Unnecessary personal data in the maintained example | Fictional contact information; original artifacts remain private and unchanged |

The no-argument Task constructor with fixed demo data was removed from the maintained API. Blank fields now fail deliberately; original non-null/maximum-length checks did not always prohibit them. These are recorded maintenance decisions, not claims that the original course rubric required every new rule.
