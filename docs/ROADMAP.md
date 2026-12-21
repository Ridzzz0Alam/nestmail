# NestMail roadmap

Each step ends with something usable. Work through them in order; tick items as they land.

## Step 1: Zoho account and Inbox (done in the starter project, needs a first run on a phone)
- [x] Setup screen: address, name, app password, Zoho region, editable servers
- [x] Check the sign-in with both IMAP and SMTP before saving
- [x] App password encrypted with an Android Keystore key
- [x] Inbox: newest 50 messages, pull to refresh, unread in bold
- [x] Open a message: HTML in a sandboxed view (no JS, no remote pictures), or plain text
- [x] Unit tests for the Zoho server settings
- [ ] First successful build in Android Studio
- [ ] Signed in on the OnePlus 7 (Android 12) and on one other phone or emulator

## Step 2: Reading properly
- [ ] Folder list (Sent, Drafts, Archive, Spam, Trash, own folders) and switching folders
- [ ] Local cache with Room so the Inbox opens instantly and works offline
- [ ] Load older mail when scrolling to the end (paging by UID)
- [ ] Attachments: list them, open or save them (document picker), share them
- [ ] "Show pictures" for one message / always for a sender
- [ ] Mark read/unread, flag, delete (to Trash), archive, move

## Step 3: Writing
- [ ] Compose: To/Cc/Bcc, subject, body; send through SMTP
- [ ] Reply, Reply all, Forward with the original quoted
- [ ] Copy of sent mail saved to the Sent folder over IMAP
- [ ] Drafts saved automatically; outbox that retries when offline
- [ ] Attachments from the phone; signature per account

## Step 4: New mail in the background
- [ ] Periodic check with WorkManager (every 15 min, the Android minimum)
- [ ] Optional "instant mail": foreground service holding IMAP IDLE (needs a permanent notification)
- [ ] New-mail notifications (ask for permission only on Android 13+)
- [ ] OnePlus/OxygenOS: guide the user to turn off battery optimisation for the app

## Step 5: More accounts
- [ ] Several accounts in AccountStore and SecretStore (key per account)
- [ ] Combined Inbox plus each account's own folders
- [ ] Personal account: plain IMAP, or Google sign-in (OAuth) if it is Gmail

## Later ideas
- Search (server-side IMAP SEARCH plus the local cache)
- Dark mode for HTML mail
- Widgets, conversation view, swipe actions
