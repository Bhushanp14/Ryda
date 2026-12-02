# Product Visuals and Stageshow

## Scope

Stageshow is a specialized skill and React kit for creating faux product UI illustrations and scripted demonstrations. It is appropriate for:
- Marketing hero illustrations
- Feature cards
- Product screenshots or staged product scenes
- Bento grids
- Cursor walkthroughs
- Animated demonstrations of a product interaction
- Documentation visuals

It is not browser automation, and its scripted cursor does not operate the real application. It is not a substitute for designing the actual product UI.

## The core idea

Create a believable product scene, simplified to what the viewer needs, framed intentionally, with motion that has a clear cause.

## Plan before implementation

For each illustration or demo, define:
1. **Placement:** where it appears and at what dimensions.
2. **Focal object:** what the viewer should notice first.
3. **Story:** what changes or what action is demonstrated.
4. **Payoff:** what the viewer should understand at the end.
5. **Omissions:** what detail can be removed without losing product truth.
6. **Visual language:** the real product's colors, typography, icons, chrome, and content.
7. **Motion:** whether it is still, loops, plays once, or responds to hover.

## Simplify without losing context

A useful illustration is neither a dense full application nor an empty wireframe.

- Keep meaningful words and data where they explain the story.
- Use simplified filler for secondary information.
- Preserve enough product context for the scene to be recognizable.
- Give the focal object enough space.
- Avoid making every object equally prominent.
- Avoid a screenshot merely pasted into a decorative card.
- Do not invent logos or use generic AI decoration as a substitute for product identity.

## Motion principles

- Every cursor movement should have a reason.
- Every state change should be caused by an action or system event.
- Keep the story short and easy to understand.
- Make the final payoff readable.
- Do not animate merely to add activity.
- Preserve continuity of objects and data across beats.
- Consider a still or reduced-motion frame as a complete communication artifact.

## Rehearsal

When using the original Stageshow kit:
- Start from the closest supplied example.
- Inspect the still before refining animation.
- Review at the intended display width and a narrow phone width.
- Watch the entire sequence, including the loop seam.
- Inspect all important states and transitions.
- Check reduced motion.
- Compare the result with the relevant example and the actual brief.
- Record what was checked and what was not.

## Integration rule

Use the real product's design system and assets when the illustration represents an existing product. The illustration should reinforce the product's identity, not introduce a disconnected visual language.

## Upstream source

Repository: https://github.com/benjitaylor/skills/tree/main/stageshow

The original repository includes the skill instructions, React kit, examples, and detailed references. This knowledge file is a concise integration guide, not a replacement for those materials.
