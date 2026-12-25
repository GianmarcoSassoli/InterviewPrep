# Music Player

A family uses this application to make playlists and to listen to music in the living room.

## Player rules

- The songs of a playlist have the order that people give them. A song can move to another place, and the others make room for it.
- The player goes around the playlist for ever: after the last song there is the first one, and before the first song there is the last one.
- Shuffle plays all the songs of the playlist in a random order. The playlist itself does not change.
- The songs played recently are the last five, each one only once. The latest one is at the top.
- The most played songs are the three that people listened to the most. Two different songs can have the same title.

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

## Ticket MUS-20

**From:** Viola, who makes the playlists of the family

I am preparing the music for my birthday party and I am going crazy. I sent Last Summer to the top of the list: now it is there twice, and Blue Room has disappeared! I put it back, I tried with another song and it was the same. Also, my brother pressed Back while the first song was playing and the page said that something went wrong. The party is on Saturday!

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
