# Generateur QR autonome

Ce consumer autonome ecoute la file RabbitMQ durable `qrcode`. Pour chaque message
`{"patientId": 123}`, il genere une image JPEG. Les fichiers sont ecrits sous
`{repertoire}/patient/{id}/qrcode/{id}-qrcode.jpeg`, chemin servi par le VirtualHost
Apache CDN.

## Configuration

1. Depuis la racine du depot, creer `.env` a partir de `.env.example` et choisir
   un identifiant et un mot de passe locaux pour RabbitMQ.
2. Copier `qrcode_generator/qrcode.properties.example` vers
   `qrcode_generator/qrcode.properties`, puis configurer ses identifiants RabbitMQ
   et adapter `repertoire` et `url.php`.
3. Configurer les memes identifiants RabbitMQ dans
   `src/main/resources/config.properties` ou dans les variables d'environnement
   `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER` et `RABBITMQ_PASSWORD`.
   Les variables d'environnement sont prioritaires.
4. Les fichiers `.env`, `config.properties` et `qrcode.properties` contiennent
   des configurations locales et ne doivent pas etre commites.

Ne pas mettre de secret dans les fichiers d'exemple ni committer les fichiers de
configuration locaux ou le JAR genere.

## Construction et execution

Depuis la racine du depot :

```sh
docker compose up -d rabbitmq
cp qrcode_generator/qrcode.properties.example qrcode_generator/qrcode.properties
# Modifier qrcode_generator/qrcode.properties avant execution.
mvn -f qrcode_generator/pom.xml package
./run_qr_generator.sh
```

L'application Java publie un message persistant dans `qrcode` apres la creation
du patient. Le consumer acquitte le message apres generation (ou si le QR code
existe deja) et le remet dans la file en cas d'echec. La file est declaree
durable par le producer et le consumer.

L'interface de gestion RabbitMQ est disponible localement sur
`http://localhost:15672`. Le compte `guest` n'est pas utilise par defaut : le
broker utilise les identifiants de `.env`.
