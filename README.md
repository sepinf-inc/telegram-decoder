# telegram-decoder

Telegram decoder plugin used by the [IPED](https://github.com/sepinf-inc/IPED) project
to parse the serialized objects (blobs) stored in the database of Telegram for Android.

The parsing code is the `org.telegram.tgnet` package copied from the official client
[TelegramMessenger/Telegram-Android](https://github.com/TelegramMessenger/Telegram-Android)
(formerly `DrKLO/Telegram`), compiled against minimal stubs of the Android/app classes it depends on.

Modules and licenses:

- `telegram-decoder-api`: interfaces used by IPED — Apache v2
- `telegram-decoder-impl`: upstream `tgnet` code, stubs and `DecoderTelegram` — GNU GPL v3

## Build

Requires JDK 11+ and Maven:

```sh
mvn clean install
```

## Branches

- `main`: released code (upstream `tgnet` + local customizations).
- `DrKLO/Telegram`: pristine copy of upstream `tgnet` (the branch keeps the former name of the upstream
  repository). Never edit it by hand.
- `update_x.y.z`: branch where `DrKLO/Telegram` is merged into `main`.

## Local customizations

Changes made to upstream files in `org/telegram/tgnet` (check them after each merge):

- `ConnectionsManager.java` removed; `TextUtils.java` added.
- `TLParseException.java`: UI debug notification in `doThrowOrLog` commented out (parse errors still throw
  when `exception` is true; `DecoderTelegram` relies on it to reject blobs it cannot fully decode).
- `TLObject.java`: `TLdeserialize` asks `PotatoTL.create` for the constructors it does not know (see
  Potato Chat below).
- `TLRPC.java`: `TranslateController` usage removed.
- `tl/TL_stars.java`: `PaidReactionPrivacy.getDialogId()` returns `0`.
- `tl/TL_stories.java`: `StoryPrivacyBottomSheet` usage removed.

Prefer adding a stub over editing an upstream file: each edit is a future merge conflict.

## Potato Chat

Potato Chat (Java package `org.tato`) is a fork of Telegram for Android that keeps 32 bit ids and has its own
constructors for messages, users, file locations and several media and service actions. They are all in
`telegramdecoder.potato.PotatoTL`, outside the upstream code.

The only hook is in `TLObject.TLdeserialize`: when the upstream dispatcher does not know a constructor, it asks
`PotatoTL.create(type, constructor)`. This finds the Potato objects at any nesting level (e.g. the file location
inside the photo sizes) with no change to `TLRPC.java`.

The layouts were copied from the `readParams` methods of the decompiled app (TatoTalk 26112010); the comment
of each class names the obfuscated app class. To add a constructor, find it in the dispatcher of the type in
the decompiled `org.tato.tgnet.d0` (the equivalent of `TLRPC`) and add the class and its case to `PotatoTL`.

Not supported: the media `0xeb8623b0` (rich url), `0x2f03b0ea` (game share) and `0x42439227` (payment).

## Upgrade

1. Clone or update the upstream project in a separate folder:

```sh
cd ..
git clone https://github.com/TelegramMessenger/Telegram-Android.git Telegram   # or: cd Telegram && git pull origin master
cd Telegram
grep -E 'APP_VERSION_(NAME|CODE)' gradle.properties  # version for the commit message
git log -1 --format=%h                               # commit for the commit message
```

2. Copy the upstream files into the `DrKLO/Telegram` branch:

```sh
cd ../telegram-decoder
git checkout DrKLO/Telegram
git pull origin DrKLO/Telegram

rm -rf telegram-decoder-impl/src/main/java/org/telegram/tgnet/*
cp -r ../Telegram/TMessagesProj/src/main/java/org/telegram/tgnet/* telegram-decoder-impl/src/main/java/org/telegram/tgnet/

git add -A
git commit -m "update to x.x.x (xxxx) TelegramMessenger/Telegram-Android@xxxxxxx"
git push origin DrKLO/Telegram
```

3. Merge it into a new branch and set the version `x.y.z-SNAPSHOT` in the three `pom.xml`:

```sh
git checkout main
git pull origin main
git checkout -b update_x.y.z
git merge DrKLO/Telegram
```

4. Resolve the conflicts, keeping the upstream code and re-applying the local
   customizations listed above. Before committing:
   - delete merge leftovers (`*.orig`, `*_BACKUP_*`, `*_BASE_*`, `*_LOCAL_*`, `*_REMOTE_*`):
     they break the build;
   - run `mvn clean compile`. For each new class referenced by upstream code
     (`cannot find symbol`), add a stub with the same package and signature
     under `telegram-decoder-impl/src/main/java`, keeping upstream values for
     flags/helpers used while parsing.

5. Test with IPED, commit, push and open a pull request to `main`.
