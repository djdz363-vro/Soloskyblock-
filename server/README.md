# Temporary GitHub Codespaces test server

This directory is the runtime location for a disposable PaperSpigot 1.8.8 test server. The server JAR, plugin JAR, server configuration, worlds, player data, logs and plugin data are generated in the Codespace and ignored by Git. Do not commit runtime files.

## Create the Codespace

1. Open the repository's `wabi-test` branch and choose **Code → Codespaces → Create codespace on wabi-test**, or use the direct link:
   `https://codespaces.new/djdz363-vro/Soloskyblock-/tree/wabi-test`
2. Choose the 2-core machine (the default 2-core option is sufficient for this test). The repository's Dev Container configuration runs `scripts/setup-codespace-server.sh` on first creation.
3. Wait for Maven's `BUILD SUCCESS` and the Paper checksum verification. Setup prepares the server but deliberately leaves the Minecraft EULA set to `false`; it does not accept the agreement for you.

The Codespace must be created from the personal repository owner account to use that account's included free Codespaces quota. On GitHub Free personal accounts, the included allowance is 120 core-hours and 15 GB-month storage; a 2-core Codespace consumes 2 core-hours per active hour. A Codespace stops after its configured idle timeout and has a maximum 12-hour lifetime. Stop it when testing is finished.

## Claim the public Minecraft tunnel

The server uses TCP 25565 and the Playit agent. First, read the [Minecraft EULA](https://aka.ms/MinecraftEULA). Only if you agree to it, enable the server and then claim the tunnel:

```bash
sed -i 's/^eula=false$/eula=true/' server/eula.txt
bash scripts/start-codespace-server.sh
```

GitHub's HTTP-style forwarded URL is not the address to enter into Minecraft.

1. The Codespace start script launches the Playit agent in a background tmux session.
2. In a second Codespace terminal, run `playit setup`. Follow the claim URL/code it displays and authorize the agent in your Playit account.
3. In the Playit dashboard, create a **Minecraft Java** tunnel for this agent. Use local address `127.0.0.1`, local port `25565`, and a free Minecraft Java endpoint. Do not select a paid custom TCP tunnel.
4. Copy the Minecraft address assigned by Playit.

The Playit free plan supports Minecraft Java and does not require a payment card. Its free account includes up to four TCP and four UDP ports and two running agents.

## Whitelist yourself and join

The server starts with `online-mode=true` and `white-list=true`. From the Codespace terminal:

```bash
tmux attach -t solo-mc
```

At the Minecraft console, run these commands, replacing the placeholder with your exact Minecraft Java username:

```text
whitelist add YOUR_MINECRAFT_USERNAME
op YOUR_MINECRAFT_USERNAME
```

Detach from tmux without stopping the server by pressing **Ctrl+B**, releasing both keys, then pressing **D**.

Open **Minecraft Java Edition 1.8.8 or 1.8.9**, choose Multiplayer → Direct Connect, and enter the Playit address. This test server is Java Edition, not Bedrock/MCPE.

## Update the plugin during the session

After new changes are pushed to `wabi-test`, update the Codespace and rebuild:

```bash
git pull origin wabi-test
mvn -B -f plugin/pom.xml clean package
cp plugin/target/SoloSkyblock-1.0.0.jar server/plugins/SoloSkyblock-1.0.0.jar
```

Then restart the server from the Codespace terminal:

```bash
bash scripts/stop-codespace-server.sh
bash scripts/start-codespace-server.sh
```

Check startup and plugin errors with:

```bash
tail -f server/logs/latest.log
```

## Stop and delete

Gracefully stop the game server and Playit agent:

```bash
bash scripts/stop-codespace-server.sh
```

Then stop the Codespace from the GitHub Codespaces page. Delete the Codespace when you no longer need its test world or files. Deleting it removes the temporary world and its runtime state; it does not change the Git repository or `main` branch.
