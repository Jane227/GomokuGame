# H2 Database Setup

## Quick Start

Your project uses **H2 Database** - a simple, embedded database that requires no separate installation.

## Database Details

- **Type**: H2 (embedded, file-based)
- **Location**: `./data/boardgame.mv.db` (auto-created)
- **JDBC URL**: `jdbc:h2:./data/boardgame`
- **Username**: `sa`
- **Password**: _(leave empty)_

## Viewing Your Data

### Option 1: Run the application
When you run the application, the H2 web console will automatically start.

### Option 2: Use the standalone script
Run the H2 console independently:
```bash
./start-h2-console.sh
```

**Access Console**: http://localhost:8082

### Console Login:
1. Open http://localhost:8082 in your browser
2. Use these settings:
   - **Driver Class**: `org.h2.Driver`
   - **JDBC URL**: `jdbc:h2:./data/boardgame`
   - **User Name**: `sa`
   - **Password**: _(leave blank)_
3. Click "Connect"

## Database Tables

1. **boards** - Stores board configurations
2. **games** - Stores game history and state

## That's It!

No installation, no separate server needed. Just run your app and the database works! 🎉
