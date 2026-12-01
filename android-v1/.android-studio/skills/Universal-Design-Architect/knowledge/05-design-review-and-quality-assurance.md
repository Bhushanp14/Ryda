# Design Review and Quality Assurance

## Purpose

Turn design quality into a repeatable review process. Do not approve a UI because the prompt was detailed, the agent sounded confident, or the component code looks clean.

## Review levels

### 1. Product and UX review
- Does the experience solve the intended user problem?
- Is the primary action obvious?
- Is information presented in the order users need it?
- Are labels and instructions understandable?
- Are important consequences visible before commitment?
- Does the user know what happened and what to do next?

### 2. Flow and state review
- Are all important states represented?
- Does loading explain what is happening?
- Are empty states useful?
- Are errors recoverable?
- Are success states clear?
- Are pending or uncertain states honest?
- Can users undo or safely retry where appropriate?
- Are transitions and back navigation coherent?

### 3. Visual review
- Is there a clear visual hierarchy?
- Does the layout fit the content and task?
- Is density appropriate?
- Are typography and spacing consistent?
- Are components aligned and proportionate?
- Does the interface have a product-specific point of view?
- Does it avoid accidental generic AI patterns?

### 4. Responsive and accessibility review
- Check relevant phone, tablet, and desktop widths.
- Check text wrapping, overflow, and long content.
- Check keyboard navigation and visible focus.
- Check labels and accessible names.
- Check contrast and touch target size.
- Check reduced-motion behavior when motion is present.
- Check localization expansion if the product supports multiple languages.

### 5. Technical UI review
When relevant, inspect:
- Loading performance and layout shifts
- Broken assets and missing fonts
- Console errors
- Responsive breakpoints
- Form validation behavior
- Semantic HTML and accessibility issues
- State persistence and interrupted requests

Use a suitable audit tool where available. A tool's "pass" is evidence, not a substitute for visual and task-based review.

## Review the whole journey

Use the product as a real user would:
1. Start from the actual entry point.
2. Complete the main task.
3. Navigate to a related task.
4. Return to a previous area.
5. Trigger an error or interruption.
6. Recover.
7. Repeat at a narrow viewport.

Record each point where the product feels inconsistent or leaves the user uncertain.

## Prioritize findings

A practical order:
1. Broken or unsafe task behavior
2. Missing or misleading system feedback
3. Dead ends and unrecoverable errors
4. Confusing hierarchy or navigation
5. Inconsistent patterns and terminology
6. Responsive and accessibility problems
7. Visual craft and decorative refinements

For each finding, include:
- What the user sees or experiences
- Where it occurs
- Why it matters
- Severity or priority
- Recommended correction
- How to verify the correction

## Impeccable integration

The Impeccable skill is the detailed upstream workflow for design shaping and refinement. Its documented command families include:
- `shape` for planning UX/UI before code
- `init` for capturing product context
- `document` for documenting an existing design system
- `extract` for identifying reusable tokens and components
- `critique` for design review
- `audit` for technical quality checks
- `polish`, `harden`, `onboard`, `adapt`, and other focused refinement workflows

The exact command set and behavior may change by version. Read the installed upstream skill's own `SKILL.md` and references before invoking it.

## Stageshow integration

Use Stageshow's own rehearsal process for authored product illustrations and animated demonstrations. Its guidance emphasizes planning the composition and story before code, comparing against its examples, checking the still and animation at intended sizes, and reviewing the rendered frames.

Do not apply Stageshow's specialized illustration rules as universal rules for ordinary application screens.
