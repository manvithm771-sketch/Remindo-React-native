# ReminDO - Call Reminder

A React, TypeScript, and Vite personal productivity web application that delivers local incoming reminder calls with spoken text-to-speech briefings, daily automations, weather reports, To-Do tracking, and Dropbuy target-price tracking.

## Core Features

- **Reminder Calls**: Schedule one-time, daily, or weekly reminders with custom titles, spoken descriptions, and an interactive incoming call overlay using the Web Speech API and synthesized ringtone audio.
- **Automations**:
  - **Call Weather Report**: Live city/district weather lookups via Open-Meteo with scheduled daily spoken weather briefings.
  - **Tablets Reminder**: Medication schedules with time-windowed meal timing options (Before/After Breakfast, Lunch, Dinner).
  - **Auto Reminder**: Daily recurring task reminders with motivational spoken prompts.
  - **Hydration Reminder**: Scheduled daily water-break reminders with preset and custom fluid quantities.
  - **Dropbuy**: Track product links, current/target prices, check intervals, and interactive SVG price-history charts.
- **To-Do & Progress Tracker**: Daily task creation with calendar date/time pickers, swipe gestures to complete or mark missed, motivational quotes, calendar view, and Completed/Pending/Missed progress tracking.
- **Settings & Onboarding**: Local account onboarding, profile photo upload and editing, permissions status overview, FAQ, feedback links, and privacy policy.

## Tech Stack

- React 19 + TypeScript
- Vite 7
- Tailwind CSS v4
- Lucide React icons
- Local persistence via `localStorage`

## Development

```bash
npm install
npm run dev
```

## Build & Lint

```bash
npm run build
npm run lint
```
