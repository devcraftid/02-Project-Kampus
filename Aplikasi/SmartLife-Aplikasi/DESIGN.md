---
name: SmartLife
colors:
  surface: '#f8f9ff'
  surface-dim: '#cbdbf5'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e5eeff'
  surface-container-high: '#dce9ff'
  surface-container-highest: '#d3e4fe'
  on-surface: '#0b1c30'
  on-surface-variant: '#434655'
  inverse-surface: '#213145'
  inverse-on-surface: '#eaf1ff'
  outline: '#737686'
  outline-variant: '#c3c6d7'
  surface-tint: '#0053db'
  primary: '#004ac6'
  on-primary: '#ffffff'
  primary-container: '#2563eb'
  on-primary-container: '#eeefff'
  inverse-primary: '#b4c5ff'
  secondary: '#006c49'
  on-secondary: '#ffffff'
  secondary-container: '#6cf8bb'
  on-secondary-container: '#00714d'
  tertiary: '#784b00'
  on-tertiary: '#ffffff'
  tertiary-container: '#996100'
  on-tertiary-container: '#ffeedd'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dbe1ff'
  primary-fixed-dim: '#b4c5ff'
  on-primary-fixed: '#00174b'
  on-primary-fixed-variant: '#003ea8'
  secondary-fixed: '#6ffbbe'
  secondary-fixed-dim: '#4edea3'
  on-secondary-fixed: '#002113'
  on-secondary-fixed-variant: '#005236'
  tertiary-fixed: '#ffddb8'
  tertiary-fixed-dim: '#ffb95f'
  on-tertiary-fixed: '#2a1700'
  on-tertiary-fixed-variant: '#653e00'
  background: '#f8f9ff'
  on-background: '#0b1c30'
  surface-variant: '#d3e4fe'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  headline-sm:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.05em
  label-sm:
    fontFamily: Inter
    fontSize: 10px
    fontWeight: '600'
    lineHeight: 12px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  gutter: 16px
  margin-mobile: 16px
  margin-desktop: 48px
  max-width-content: 1200px
---

## Brand & Style

The design system is built on the principles of **Modern Corporate Minimalism** with heavy influence from Material Design 3. The objective is to facilitate "calm productivity" by reducing cognitive load through generous white space, a systematic hierarchy, and a professional aesthetic.

The interface targets busy professionals and students who require a reliable, trust-inspiring environment to manage tasks and finances. By utilizing a refined, systematic approach, the UI evokes a sense of order and competence. The style avoids unnecessary ornamentation, focusing instead on functional clarity and accessibility through soft geometry and logical layering.

## Colors

The color palette is anchored by **Productive Blue**, a high-trust primary hue used for main actions and brand presence. **Success Green** is reserved for positive reinforcement, such as completed habits and upward financial trends. **Focus Orange** acts as a high-visibility accent for time-sensitive tasks and critical reminders.

The background uses a cool-toned off-white to prevent screen glare and reduce eye strain during long planning sessions. Surface colors are strictly white to provide maximum contrast for content. Semantic colors (error, warning, info) should follow standard accessibility ratios against the white surface.

## Typography

The design system utilizes **Inter** for all roles to leverage its exceptional legibility and systematic character widths. 

- **Headlines:** Use tighter letter-spacing and heavier weights to create a strong visual anchor for page titles and section headers.
- **Body Text:** Optimized for readability with a standard 1.5x line height.
- **Labels:** Used for metadata, categories, and small UI hints. Label-sm utilizes an uppercase transform to distinguish it from body text at small scales.
- **Mobile scaling:** Headlines scale down on mobile devices to ensure titles do not wrap awkwardly or consume excessive vertical space.

## Layout & Spacing

This design system employs a **4px baseline grid** to ensure mathematical harmony between all elements. 

- **Desktop:** A 12-column fluid grid with a 1200px max-width container. Content is centered with large 48px margins to maintain a focused, professional feel.
- **Tablet:** An 8-column fluid grid with 24px margins.
- **Mobile:** A 4-column fluid grid with 16px margins. 

Vertical spacing should prioritize grouping related items (8px or 16px) and separating distinct sections (32px or 48px). All interactive touch targets must maintain a minimum size of 44x44px regardless of the visual scale.

## Elevation & Depth

Hierarchy is established using **Tonal Layering** and **Ambient Shadows** consistent with Material 3 principles. 

- **Level 0 (Background):** The base `#F8FAFC` layer.
- **Level 1 (Surface):** White cards with a subtle, highly diffused shadow (4px blur, 2% opacity, neutral tint). Used for list items and secondary content.
- **Level 2 (Elevated):** White cards with a more pronounced shadow (12px blur, 6% opacity). Used for active states or elements requiring user attention.
- **Level 3 (Overlay):** Used for modals and floating action buttons (24px blur, 10% opacity).

Avoid harsh borders. Instead, use thin 1px strokes in a light neutral color (#E2E8F0) only when elements need separation on the same elevation level.

## Shapes

The shape language is defined by **Friendly Geometry**. A base roundedness of 8px (`0.5rem`) is applied to standard components like input fields and small buttons. 

Larger containers, such as task cards and dashboard modules, utilize the `rounded-xl` setting of **16px** to appear modern and approachable. This soft curvature balances the professional "Productive Blue" palette, ensuring the app feels like a helpful assistant rather than a rigid corporate tool.

## Components

- **Buttons:** Primary buttons are solid "Productive Blue" with white text and 8px rounded corners. Secondary buttons use a light blue ghost style or outline.
- **Cards:** The core container of the app. Cards use a 16px corner radius, white background, and Level 1 elevation. Padding within cards should be a consistent 16px or 24px.
- **Input Fields:** Outlined style with a 1px border (#CBD5E1). On focus, the border thickens to 2px and changes to Productive Blue.
- **Chips:** Used for categories and tags. These should have a pill-shape (full radius) and use low-saturation versions of the primary/secondary colors with dark text.
- **Progress Bars:** Utilize "Success Green" for habit completion and "Productive Blue" for general task progress. The track should be a light neutral gray.
- **Lists:** Clean, borderless rows separated by 1px dividers or subtle vertical spacing. Use "Label-md" for metadata like time-stamps or category tags.
- **Checkboxes:** When checked, they fill with Productive Blue and show a white checkmark. The animation should be a subtle scale-in.