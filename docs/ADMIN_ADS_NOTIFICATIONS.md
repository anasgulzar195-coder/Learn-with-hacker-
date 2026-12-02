# Admin, Promotions and Push Notifications

## Chosen behavior
- Admin entry point is inside the Android app.
- Promotions support text and image creative, optional destination URL, placement and schedule.
- Announcements are separate from promotions and support normal/important/urgent priority.
- Student-facing items are visible only while enabled and within their schedule window.
- Push notifications complement in-app announcements.

## Database
Run `supabase/migrations/0002_admin_ads_announcements_push.sql` after migration 0001.

## Securely grant the first admin
1. Register the owner through Supabase Auth.
2. Locate that account UUID in Supabase Authentication > Users.
3. In SQL Editor, run `insert into public.admin_users(user_id) values ('OWNER_AUTH_UUID');`.
4. Never add a public admin self-registration path. Never put the `service_role` or Firebase service credentials in the Android app.

## Remaining before production
- Connect Admin screen to Supabase Auth and role check; current screen is a UI scaffold and does not authenticate or publish.
- Implement image upload to a private Storage bucket with admin-only write policies and signed read URLs.
- Implement create/edit/pause/delete and scheduling calls for promotions and announcements.
- Add Firebase project, Android google-services configuration, notification permission handling, FCM token upsert to `push_devices`, and server-side FCM delivery.
- Add audit logs, ad disclosures/consent, privacy policy and Play Console Data Safety declarations.
- Test on physical Android devices and verify RLS with student and admin accounts.
