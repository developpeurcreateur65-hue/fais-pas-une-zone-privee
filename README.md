# MTN VPN Cameroun

Première base Android pour gérer localement des profils VPN destinés à MTN au Cameroun.

## État actuel

- Import local de fichiers `.ovpn` (OpenVPN) et `.conf` (souvent WireGuard).
- Les fichiers restent dans le stockage privé de l’application; ils ne sont ni envoyés ni publiés.
- Aucun serveur, identifiant ou clé privée n’est intégré au dépôt.
- La connexion VPN n’est pas encore implémentée. Le protocole exact doit être confirmé avant d’ajouter l’adaptateur de connexion.

## Ouvrir le projet

Ouvre le dépôt dans Android Studio avec JDK 17 et Android SDK 35, puis lance la configuration Gradle et exécute l’application sur un appareil Android.

N’ajoute jamais de profils VPN contenant des clés privées, mots de passe ou autres secrets au dépôt Git. Utilise l’import depuis l’application pour les tester localement.
