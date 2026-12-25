# Shared Drive

The people of an association use this application to keep their files together, in folders that they can share.

## Drive rules

- What a person can do in a folder is also what he or she can do in everything inside, until a folder further down has its own permission. The closest permission is the one that counts, also when it says no.
- A folder moves with everything inside. It cannot go inside itself, or inside one of the folders that it contains.
- A folder in the trash takes all its content with it. The search does not find it any more, until somebody takes it back.
- When a file is saved again it becomes a new version, with the next number. Only the last five versions stay, and two versions of the same file never have the same number.
- If a file with the same name is already in the folder, the new one gets a number before the extension, like "plan (1).pdf". The extension is what comes after the last dot.
- All the versions of all the files take space. The drive has 10 GB.
- With two files, the application tells which is the smallest folder to share: the one closest to them that has both files inside, at any depth.

## Run it

Use one terminal for each part. In the `backend` folder:

```
./mvnw spring-boot:run
```

In the `frontend` folder:

```
npm install
npm run dev
```

After changing Java code, stop the backend with Ctrl+C and start it again.

Run the tests with `./mvnw test` in the `backend` folder.

## Ticket DRV-240

**From:** Paola, secretary of the association

I was tidying up and, silly me, I moved Events into Summer party, and Summer party was already in Events. Now both of them are gone, with all the photos and the film of the party! They are not in the trash either. I closed everything and opened it again, and nothing. Also, for some days the number at the top has been saying that we use less than zero. I am not good at maths, but this cannot be right.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
