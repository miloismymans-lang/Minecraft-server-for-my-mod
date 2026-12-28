# Deployment Guide - Free Hosting Options

## Overview

Your signaling server needs to be accessible from both Minecraft and Android devices. Here are the best **FREE** hosting options.

---

## Option 1: Railway.app (Recommended ⭐)

**Why:** No sleep, $5/month free credit (~500 hours), fast deployment

### Steps:

1. **Sign up at [railway.app](https://railway.app)**
   - Use GitHub to sign in

2. **Click "New Project" > "Deploy from GitHub repo"**
   - Authorize Railway to access your repos
   - Select your Facetime repo

3. **Configure the deployment:**
   - Root directory: `/server`
   - Build command: `npm install` (auto-detected)
   - Start command: `npm start` (auto-detected)

4. **Get your URL:**
   - Click on your service
   - Go to "Settings" > "Networking"
   - Copy the public URL (e.g., `facetime-production.up.railway.app`)

5. **Update your code:**
   - In Minecraft mod: `CallManager.java` → `private static final String SERVER_URL = "wss://facetime-production.up.railway.app";`
   - In Android app: `SignalingClient.kt` → `serverUrl: String = "wss://facetime-production.up.railway.app"`
   - **Important:** Use `wss://` not `ws://`

6. **Rebuild and test!**

---

## Option 2: Render.com

**Why:** 750 free hours/month, easy setup

### Steps:

1. **Sign up at [render.com](https://render.com)**

2. **Click "New +" > "Web Service"**
   - Connect your GitHub repo
   - Select the repo

3. **Configure:**
   - Name: `facetime-server`
   - Root Directory: `server`
   - Runtime: Node
   - Build Command: `npm install`
   - Start Command: `npm start`
   - Instance Type: Free

4. **Deploy**
   - Wait 2-3 minutes
   - Copy the URL: `https://facetime-server.onrender.com`

5. **Update your code:**
   - Use `wss://facetime-server.onrender.com` in both mod and app

**⚠️ Note:** Free tier sleeps after 15 min of inactivity. First connection takes 30-60s to wake up.

---

## Option 3: Fly.io

**Why:** 3 free VMs, choose your region, no sleep

### Steps:

1. **Install Fly CLI:**
   ```bash
   # Windows (PowerShell)
   iwr https://fly.io/install.ps1 -useb | iex
   
   # Mac/Linux
   curl -L https://fly.io/install.sh | sh
   ```

2. **Login:**
   ```bash
   flyctl auth login
   ```

3. **Deploy from server folder:**
   ```bash
   cd server
   flyctl launch
   # Answer prompts:
   # - App name: facetime-server
   # - Region: Choose closest to you
   # - Setup Postgres: No
   # - Deploy now: Yes
   ```

4. **Get your URL:**
   ```bash
   flyctl info
   # Copy the hostname: facetime-server.fly.dev
   ```

5. **Update your code:**
   - Use `wss://facetime-server.fly.dev`

---

## Option 4: Glitch.com (Easiest!)

**Why:** No CLI needed, edit in browser, instant preview

### Steps:

1. **Go to [glitch.com](https://glitch.com)**

2. **Click "New Project" > "Import from GitHub"**
   - Paste your repo URL
   - Wait for import

3. **Navigate to server folder:**
   - If your project structure has `/server`, you might need to move files to root
   - Or create a new Glitch project and copy just the server files

4. **Alternative - Manual Setup:**
   - New Project > hello-express
   - Delete existing files
   - Upload your `server.js` and `package.json`
   - Glitch auto-installs and runs

5. **Get your URL:**
   - Click "Share" > "Live Site"
   - Copy URL: `https://your-project.glitch.me`

6. **Update your code:**
   - Use `wss://your-project.glitch.me`

**⚠️ Note:** Also sleeps after 5 min inactivity

---

## Option 5: Heroku (Classic Choice)

**Why:** Reliable, well-known, 1000 free hours/month

### Steps:

1. **Install Heroku CLI:**
   - Download from [heroku.com/cli](https://devcenter.heroku.com/articles/heroku-cli)

2. **Login:**
   ```bash
   heroku login
   ```

3. **Create app:**
   ```bash
   cd server
   heroku create facetime-server
   ```

4. **Deploy:**
   ```bash
   git init
   git add .
   git commit -m "Deploy to Heroku"
   heroku git:remote -a facetime-server
   git push heroku main
   ```

5. **Get URL:**
   ```bash
   heroku open
   # URL: https://facetime-server.herokuapp.com
   ```

6. **Update your code:**
   - Use `wss://facetime-server.herokuapp.com`

---

## Option 6: For Local Testing - ngrok

**Why:** Test before deploying, no account needed for basic use

### Steps:

1. **Download [ngrok](https://ngrok.com)**
   - Or install: `choco install ngrok` (Windows) / `brew install ngrok` (Mac)

2. **Start your local server:**
   ```bash
   cd server
   npm start
   ```

3. **In another terminal, expose it:**
   ```bash
   ngrok http 8080
   ```

4. **Copy the forwarding URL:**
   ```
   Forwarding: https://abc123.ngrok.io -> http://localhost:8080
   ```

5. **Update your code:**
   - Use `wss://abc123.ngrok.io`

**⚠️ Limitations:**
- URL changes every time you restart ngrok (unless paid)
- 40 connections per minute limit
- Good for testing only!

---

## Quick Comparison

| Service | Free Tier | Sleep? | Setup | Speed | Best For |
|---------|-----------|--------|-------|-------|----------|
| **Railway** | $5 credit/mo | ❌ No | Easy | Fast | Production |
| **Render** | 750 hrs | ✅ Yes (15min) | Easy | Fast | Production |
| **Fly.io** | 3 VMs | ❌ No | Medium | Fast | Production |
| **Glitch** | Unlimited | ✅ Yes (5min) | Very Easy | Medium | Quick Test |
| **Heroku** | 1000 hrs | ✅ Yes | Medium | Fast | Production |
| **ngrok** | 40 req/min | ❌ No | Very Easy | Fast | Local Test |

---

## After Deployment Checklist

✅ Server is running (visit the URL in browser - should see WebSocket server page)

✅ Updated `CallManager.java` with new server URL

✅ Updated `SignalingClient.kt` with new server URL

✅ Changed `ws://` to `wss://` (secure WebSocket)

✅ Rebuilt Minecraft mod

✅ Rebuilt Android app

✅ Tested connection from both devices

---

## Troubleshooting

### "WebSocket connection failed"
- ✅ Using `wss://` not `ws://`?
- ✅ Server URL correct? (no trailing slash)
- ✅ Server actually running? (check hosting dashboard)
- ✅ Firewall blocking? (try from different network)

### "Server keeps sleeping"
- Use Railway or Fly.io (they don't sleep on free tier)
- Or use a uptime monitor to ping it every 5 minutes (uptimerobot.com)

### "Railway ran out of credits"
- You get $5/month free (~500 hours)
- Delete unused services to save credits
- Or switch to Render (750 hours) or Fly (3 VMs unlimited)

---

## My Recommendation

**For serious use:** Railway.app
- No sleep
- Fast
- Generous free tier
- Easy to use

**For quick testing:** Glitch.com or ngrok
- Instant setup
- No CLI needed (Glitch)
- Perfect for trying it out

**Once deployed, your friends can connect from anywhere!** 🌍
