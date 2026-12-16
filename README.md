# trakt-average

## Background

### History
Everytime I watch something and it gets scrobbled to [trakt](https://trakt.tv), I meticulously rate the item. So I was always annoyed when I finished watching a season or a show and it didn't use my rated episodes to calculate my season and/or show average rating - why should I have to rate this separately, again?

### How this works
It finds shows ~~where either a season or a show is completed~~ which has watched episodes and then calculates the average over those items. Then it prints out those averages. In a second step, those values will be written back to trakt to update the season/show ratings.

### Why Java?
Because my java was getting rusty and I wanted to brush it up a little bit. Maybe I'll rewrite it in another language later, we'll see.

## Screenshot?

![A screenshot of 'trakt-average' in action](https://i.imgur.com/9EXsTLk.png)

## Configuration

Create your own API app at <https://trakt.tv/oauth/applications> and provide its credentials either as environment variables (`TRAKT_CLIENT_ID`, `TRAKT_CLIENT_SECRET`) or in `~/.config/traktaverage/app.properties` (see `app.properties.example`). Use `-Dapp.properties=<path>` or `TRAKT_CONFIG=<path>` for a different location.

On first run you'll be asked to authorize the app on trakt.tv; the tokens are stored (file mode `600`) in that file and refreshed automatically.

## How to use

### Build and run

Requires JDK 11+ and Maven.

```
mvn -q compile exec:java -Dexec.mainClass=cc.engeld.traktaverage.App
```

Run with a custom config location:

```
mvn -q compile exec:java -Dexec.mainClass=cc.engeld.traktaverage.App -Dapp.properties=/path/to/app.properties
```

### Run tests

```
mvn test
```
