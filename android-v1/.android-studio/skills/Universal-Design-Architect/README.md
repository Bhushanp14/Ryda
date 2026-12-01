# Universal Design Architect

A reusable, source-grounded design-planning skill for websites and applications.

This first version synthesizes:
- Three video transcripts supplied in `UIUX-Knowledge base.docx`
- The Impeccable coding-agent skill
- The Stageshow product-illustration skill

## What this system is for

Use this skill to plan, design, evaluate, and refine digital products. It helps an AI agent move from product understanding to a clear UX/UI brief, then into visual direction, interface structure, interaction states, implementation guidance, and quality review.

It is intentionally not a generic "make it modern" prompt. It requires product-specific decisions, real references, clear user journeys, thoughtful state design, and visual verification.

## Package structure

```text
Universal-Design-Architect/
├── SKILL.md
├── README.md
├── knowledge/
│   ├── 01-product-thinking-and-discovery.md
│   ├── 02-trust-control-and-state-design.md
│   ├── 03-premium-quality-and-product-cohesion.md
│   ├── 04-brand-direction-and-visual-differentiation.md
│   ├── 05-design-review-and-quality-assurance.md
│   └── 06-product-visuals-and-stageshow.md
├── workflows/
│   ├── project-discovery-and-ux-shaping.md
│   └── website-app-design-planning.md
└── sources/
    └── source-register.md
```

## How to use

1. Put this folder in the skills directory supported by your coding agent.
2. Start a new product-design task by invoking `Universal Design Architect` or asking the agent to follow `SKILL.md`.
3. Provide the project brief, existing screenshots/references, constraints, and relevant product files.
4. Confirm the brief and design direction before implementation.
5. Use the review workflow throughout implementation, not only at the end.

## Important boundaries

- This skill is a synthesis of the supplied sources, not a copy of the two GitHub projects.
- Impeccable and Stageshow are separate upstream projects with their own code, references, commands, and licenses. This package describes how to use their ideas and when to invoke the original tools; it does not bundle their implementations.
- Video claims, statistics, and study references are attributed to the video transcripts and are not independently verified in this package.
- The transcripts do not include the YouTube URLs. Add them to `sources/source-register.md` when available.
