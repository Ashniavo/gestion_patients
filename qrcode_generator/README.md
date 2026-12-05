# Generateur QR autonome

Ce sous-projet recupere les patients via l'API protegee de l'application et genere
une image JPEG pour chaque patient. Les fichiers sont ecrits sous
`{repertoire}/patient/{id}/qrcode/{id}-qrcode.jpeg`, chemin servi par le VirtualHost
Apache CDN.

## Configuration

1. Depuis la racine du depot, copier `qrcode_generator/qrcode.properties.example`
   vers `qrcode_generator/qrcode.properties`.
2. Renseigner `api.key` avec la meme cle que `api.key` dans la configuration de
   l'application.
3. Adapter `api.url`, `repertoire` et `url.php` a l'environnement.
4. Configurer `GESTION_PATIENTS_API_KEY` dans l'environnement du serveur PHP avec
   la meme cle API. L'URL du service PHP peut etre configuree avec
   `GESTION_PATIENTS_API_URL`.

`qrcode.properties` est ignore par Git. Ne pas y placer une cle dans le fichier
d'exemple ni committer le JAR genere.

## Construction et execution

Depuis la racine du depot :

```sh
cp qrcode_generator/qrcode.properties.example qrcode_generator/qrcode.properties
# Modifier qrcode_generator/qrcode.properties avant execution.
mvn -f qrcode_generator/pom.xml package
./run_qr_generator.sh --once
```

Le script sans `--once` utilise l'intervalle configure et continue les
synchronisations. Il ne remplace pas un QR code non vide deja genere.
