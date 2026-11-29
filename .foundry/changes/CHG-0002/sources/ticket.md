# CHG-0002: specify the owner page's pet age with Telem, and adopt Telem

Request from the owner of this fork, relayed to the Foundry builder on 29 November 2026:

> https://github.com/forter/telem-seed make sure we have this in M1 and adopted to our workflow.

What the builder was asked to do here, in the coordinator's words: write Telem flows for CHG-0001's owner-page behaviour (age in years, months under one year, every shipped language), black-box through the controller, with the clock and the owner repository faked; Cucumber-JVM as test-scope dependencies only; self-checks that must fail; then make Telem a layer the required job asks for on changes that declare behaviour.

Method: Telem, based on the Telem methodology (https://github.com/omervk/telem), as adapted in Foundry's pack skills `telem-method`, `telem-backfill` and `telem-contribute` (Foundry `5d93cd5`, adapted from forter/telem-seed `4995a9d`).
