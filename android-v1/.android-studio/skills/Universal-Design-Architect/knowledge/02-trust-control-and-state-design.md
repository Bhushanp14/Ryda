# Trust, Control, and State Design

## Central idea

Trust is not created by a logo, a hero section, or a polished success screen alone. It accumulates through many small decisions across the user's journey—especially when money, personal information, health, safety, or other high-stakes outcomes are involved.

## Three user questions

For a trust-sensitive product, design around these questions:

1. **Is this product or organization credible?**
2. **What happens if something goes wrong?**
3. **Am I still in control?**

These are prompts for design investigation, not a universal checklist that every product must display verbatim.

## Credibility before commitment

Before asking users to commit money, personal data, or significant effort:
- Explain the product's real value and important terms.
- Make fees, eligibility, limitations, and consequences visible before commitment.
- Use genuine product imagery and real examples where available.
- Keep claims specific and verifiable.
- Make the experience feel consistent across the website, onboarding, and application.
- Do not use visual polish as a substitute for evidence.

The neobank transcript describes using the payment card as a recurring brand object across the website, account setup, and app. The broader lesson is to create continuity between the promise and the product users actually receive.

## Make consequential actions predictable

For deposits, payments, transfers, purchases, account changes, or destructive actions:
- Show what the user is about to do.
- Explain the amount, fees, destination, timing, and important consequences when relevant.
- Surface warnings before the irreversible step.
- Avoid surprising fees or hidden conditions.
- Confirm successful completion with a meaningful receipt or status.
- Explain what to do when completion is delayed or uncertain.

Do not use dark patterns that increase conversion by hiding material information. Short-term conversion gains can damage long-term trust.

## Design control into the interface

Where appropriate, make important controls easy to find:
- Freeze, lock, pause, cancel, or revoke
- Change limits and permissions
- Hide sensitive information
- Review activity and history
- Contact support
- Undo or reverse a recent action when safe and technically possible

A control can reassure users even when they rarely use it. Its placement, label, and behavior must still be clear.

## Status screens are product screens

Plan status states as part of the core experience, not as afterthoughts.

| State | What the user needs |
|---|---|
| Initial / not started | What can I do? |
| Processing | What is happening? |
| Pending / on hold | Why is it waiting, and what happens next? |
| Success | What completed? What is the record? |
| Partial success | What completed and what remains? |
| Declined / failed | What failed, why if known, and what can I do? |
| Cancelled | Was it cancelled? Is any action still needed? |
| Reversed / refunded | What was restored and when? |
| Unknown / delayed | What is known, what is not known, and where can I get help? |

Use accurate language. Do not imply that a transaction is complete when it is only submitted or pending.

## Explain waiting

An unexplained wait can feel longer and more alarming than an explained one.

For a long-running action:
- State that work is in progress.
- Explain the reason for a delay when known and safe to disclose.
- Show progress only when it is real and meaningful.
- Give an expected time range only when the system can support it.
- Explain whether the user can leave the screen.
- Avoid fake progress indicators.

## Error and recovery design

An error message should answer:
1. What happened?
2. What does it mean for the user's data, money, or task?
3. What can the user do now?
4. Can the action be retried safely?
5. Is support needed?

Put the message close to the affected control or item. Preserve user input where possible. Avoid blaming the user or showing a dead-end technical code without explanation.

## Privacy and human support

When sensitive information is visible:
- Consider masking or hiding it by default or with an easy control, depending on the product context.
- Avoid exposing sensitive values in public-facing contexts.
- Explain privacy controls clearly.

When human support is part of the service:
- Make the support path discoverable at the moment of need.
- Set honest expectations for availability and response.
- Do not imply a human is available if the channel is automated or unstaffed.

## Source-specific examples

The neobank transcript discusses:
- Choosing a card before funding, to create a sense of ownership.
- Showing the received amount and fee before a deposit.
- Warning users about incorrect transfer networks.
- Designing multiple transfer and card status screens.
- Showing progress and explaining holds.
- One-tap card controls, balance privacy, reward history, and accessible support.

These are examples from a crypto/financial product. Adapt the underlying principles to the current product rather than copying financial UI patterns into unrelated apps.
