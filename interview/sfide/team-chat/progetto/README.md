# Team Chat

The people of a small company use this application to write to each other, in groups or one to one.

## Chat rules

- The chat with the latest message comes first.
- The number next to a chat counts the messages of the others that you have not read. Opening the chat marks them as read, but only for you.
- Two people have only one direct chat. It is created the first time one of them writes to the other.
- Write @ and a name to call somebody, for example @Sara. That person sees a @ next to the number until they open the chat. Nobody else does.
- Search looks in your chats only and finds the messages with all the words you write. Upper and lower case make no difference.

There is no login: choose who you are at the top of the page.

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

## Ticket TCH-27

**From:** Nina, design team

I open my chats and read everything, but the numbers next to them never go away, so I cannot tell what is new. Also, every time I choose Omar to write to him, one more empty chat with his name shows up in my list. Can you help?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
