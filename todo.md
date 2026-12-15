# Sprint 1:
- Table patient : simple
- Table utilisateur : la ou il y a des medecins et patients
- Table role : medecin, patient

Dans la table utilisateur on va mettre informations comme mail, nom, password (hashed), etc

Flow:
    Medecin:
        Login -> Page info -> crud patient (Nom, Mail, password)
    Patient:
        Login -> Page information personnel (just mail et nom);

- [x] module : authentification
  - [x] creation du service auth
  - [x] creation de fonction auth()
    - [x] check l'email 
    - [x] check mdp
    - [x] return true if all of them are true
  - [x] creation AuthController()
    - [x] appel de auth()
    - [x] if true
      - [x] we find via findByEmail and get the role
      - [x] insert into session email and role
      - [x] redirect with ModAndView
  - [x] fonction pour redirect vers la page de login
  - [x] creation du dto
  - [x] creation de la page de login

- [x] Page Home
  - [x] Creation UtilisateurService
    - [x] fonction qui charge l'utilisateur
  - [x] Creation du controller
    - [x] fonction qui charge les informations a chaque visite
      - [x] get l'email depuis la session
      - [x] charge l'utilisateur
      - [x] envoyer l'user vers la page home.jsp
  - [x] creation de la page home

- [x] Patients
  - [x] helper
    - [x] validation de formulaire
    - [x] remplir objet depuis dto
  - [x] Liste
    - [x] creation listePatient.jsp
    - [x] creation du service
    - [x] fonction getAllPatients
    - [x] creation controller
    - [x] fonction listerPatient
    - [x] boucler dans la page la liste
    - [x] ajouter un bouton ajouter, supprimer et modifier sous la colonne action
  - [x] CRUD
    - [x] creation de chaque fonction
      - [x] Create
        - [x] creation du dto pour
        - [x] creation de la page
        - [x] insert dans la base
      - [x] Update
        - [x] utiliser le dto de create
        - [x] update dans la base
      - [x] Delete
        - [x] Simple delete pour l'instant
      - [x] Read
        - [x] details dans la table patient

# Sprint 2
Ajout d'une fonction getAll et findById pour les patients
Creation d'un programme autonome pour fetch depuis l'endpoint de getAll (api)
Pour chaque patient on genere et save un code qr de format {id}-qrcode.jpeg.
Les qr seront stockés dans un repertoire ${repertoire}/patient/id/qrcode/
L'information stockee dans le qrcode est l'URL de la page PHP `http://cdn.gestion-patients.local/patient.php?id={id}`, qui lit le patient via l'endpoint findById du PatientController. Ensuite, on affiche le QR code dans la fiche du patient.
Avec VirtualHost de Apache pour le cdn.

- [x] Dans PatientController
  - [x] getAll() api pour le p-auto
  - [x] findById() api pour le php
- [x] Programme autonome
  - [x] construction d'un struct
  - [x] appel de getAll() pour avoir les donnees
  - [x] choix du repertoire
  - [x] choix de l'url php
  - [x] Pour chaque element 
    - [x] check si il y a deja un qrcode pour cet id, continue if true
    - [x] generer qrcode
    - [x] save dans le repertoire
  - [x] refetch toutes les x secondes (?)
- [x] CDN
  - [x] configurer les attributs (ServerName, DocumentRoot)
  - [x] ajouter le repertoire des qrcode dans un virtualhost de apache
- [x] fiche patient (java)
  - [x] get l'image par rapport a l'id du patient depuis le server apache (?)
    - http://{cdnBaseUrl}/patient/{id}/qrcode/{id}-qrcode.jpeg
  - [x] afficher avec img l'image
  - [x] construire une classe util pour construire le string url
- [x] Generateur autonome versionne dans `qrcode_generator/` avec configuration locale ignoree par Git

# Sprint 3
Separer les actions avec RabbitMQ (message broker).
Producer = application Java ; Consumer = `qrcode_generator` (programme autonome).
A la creation d'un patient, l'application publie un message dans la file `qrcode`
et le consumer genere le QR code correspondant.

- [x] Configurer RabbitMQ via Docker Compose et declarer la file durable `qrcode`
- [x] Demarrer RabbitMQ et verifier qu'il est actif
- [x] Producer (application Java)
  - [x] ajouter la dependance amqp-client
  - [x] configurer rabbitmq.host / port / user / password
  - [x] PatientDao.insert() retourne l'id du patient cree
  - [x] creer QrCodePublisher.publier(patientId)
  - [x] appeler le publisher dans PatientService.creer()
- [x] Consumer (`qrcode_generator`)
  - [x] ajouter la dependance amqp-client
  - [x] remplacer le polling (PatientClient) par l'ecoute de la file
  - [x] a chaque message : generer et sauvegarder le QR code (QrCodeService)
  - [x] ack si succes, nack si echec
