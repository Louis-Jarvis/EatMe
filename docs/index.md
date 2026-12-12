# EatMe overview

EatMe is an Android app for tracking food at home. The MVP is designed to work
offline: people can record food, check expiry dates, and receive reminders
without an account or network connection.

## MVP at a glance

- Add, edit, consume, and delete individual food items.
- Record a required name and expiry date, with optional quantity, category,
  storage location, and opened status.
- Browse active food grouped as expired, expiring today, expiring soon, or
  fresh.
- Receive a device-local reminder at 9:00 AM on the day before expiry.
- Keep inventory on the device so it remains available offline and after an
  app restart.

See the [architecture overview](architecture.md) for how the offline app is
structured.
