# nextGamezada
Project for managing coop video games played with friends. Manage completed games and for vote for potential future games to be played.

## Local configuration

Configure these environment variables in the IntelliJ run configuration before starting the application:

- `db_url`
- `db_username`
- `db_password`
- `steam_api_key`

Create the Steam Web API key at https://steamcommunity.com/dev/apikey. The key is sent to Steam from the backend using the `x-webapi-key` header and must not be committed to the repository or exposed to a frontend application.

The Steam app catalog is downloaded page by page on the first Steam search and cached in memory for six hours. Restarting the application clears this cache.
