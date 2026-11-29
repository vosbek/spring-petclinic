# CHG-0004: move the Foundry pin of the required job to e0ddb83

The owner's words, relayed by the coordinator on 2026-11-29, in reply to a list of items that each carried a recommendation: "thats been approved. accept all recommendations".

One of the accepted items: move the fork onto the fixed Foundry commit.

Background, from Foundry's `evidence/M1/interrogate-U9.txt`: three Opus seats found ten ways round the Telem layer of Foundry at bfe1867. Foundry e0ddb83 repaired all ten, tests first. Three of them are in the rule `evidence.telem` as the fork's job runs it:

1. A scope entry without a trailing slash matched nothing, so a behaviour change with no telem layer passed.
2. A scope file that is not valid YAML crashed the job with exit 1 instead of exit 2 (BLOCKED).
3. A scope file listed on the base whose blob Git cannot read counted as "not adopted", and the job passed.

The fork's `.telem/scope.yaml` ends each entry in "/" and parses, so none of the three affects a change today. The job is still pinned to bfe1867.
