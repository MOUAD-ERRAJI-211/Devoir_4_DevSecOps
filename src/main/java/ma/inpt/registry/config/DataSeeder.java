package ma.inpt.registry.config;

import ma.inpt.registry.dao.EvaluationRepository;
import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.model.Evaluation;
import ma.inpt.registry.model.Location;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Donnees de demonstration : 3 utilisateurs et 4 modeles si la base est vide (Devoir 1), puis un
 * complement pour le Devoir 3 (3 utilisateurs, 10 modeles, 20 evaluations) ajoute une seule fois,
 * y compris dans une base deja remplie : il sert a montrer la pagination, le tri, les filtres et la recherche.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedDevoir1();
        }
        if (!modelRepository.existsByName("bert-darija-ner")) {
            seedDevoir3();
        }
    }

    private void seedDevoir1() {
        User yassine = user("mr", "Yassine", "Alaoui", "yassine.alaoui@example.com", "INPT",
                LocalDate.of(2001, 3, 14), "0612345678", "https://randomuser.me/api/portraits/men/11.jpg",
                new Location("Avenue Allal Al Fassi", "Rabat", "Rabat-Sale", "Maroc", "+1:00"));
        User salma = user("miss", "Salma", "Bennani", "salma.bennani@example.com", "OCP Data Lab",
                LocalDate.of(1999, 11, 2), null, "https://randomuser.me/api/portraits/women/21.jpg", null);
        User karim = user("dr", "Karim", "Idrissi", "k.idrissi@example.com", "UM6P",
                null, null, null, null);
        userRepository.saveAll(List.of(yassine, salma, karim));

        modelRepository.saveAll(List.of(
                model("resnet50-flowers", "Classification de fleurs (102 classes), fine-tuning de ResNet50",
                        "pytorch", "1.0.0", List.of("vision", "classification"), yassine),
                model("churn-xgb", "Prediction du churn client pour un operateur telecom",
                        "xgboost", "2.1.0", List.of("tabular", "classification"), salma),
                model("darija-sentiment", "Analyse de sentiment sur des tweets en darija marocaine",
                        "tensorflow", "0.3.1", List.of("nlp", "classification"), salma),
                model("house-price-rf", "Regression du prix des appartements a Casablanca",
                        "sklearn", "1.2.0", List.of("tabular", "regression"), karim)));
        log.info("Donnees de demonstration inserees : 3 utilisateurs, 4 modeles");
    }

    /** Complement du Devoir 3 : des modeles varies (frameworks, tags, telechargements) et des evaluations. */
    private void seedDevoir3() {
        User nadia = user("dr", "Nadia", "Chraibi", "nadia.chraibi@example.com", "INPT",
                LocalDate.of(1988, 6, 25), "0661122334", "https://randomuser.me/api/portraits/women/44.jpg",
                new Location("Boulevard Zerktouni 120", "Casablanca", "Casablanca-Settat", "Maroc", "+1:00"));
        User omar = user("mr", "Omar", "Tazi", "omar.tazi@example.com", "Inwi AI Lab",
                LocalDate.of(1997, 1, 9), null, "https://randomuser.me/api/portraits/men/32.jpg",
                new Location("Rue de Fes 15", "Tanger", "Tanger-Tetouan", "Maroc", "+1:00"));
        User lea = user("miss", "Lea", "Martin", "lea.martin@example.com", "Sorbonne Universite",
                LocalDate.of(2000, 9, 30), null, null,
                new Location("Rue Saint-Jacques 54", "Paris", "Ile-de-France", "France", "+1:00"));
        userRepository.saveAll(List.of(nadia, omar, lea));

        MlModel bert = model("bert-darija-ner", "Reconnaissance d'entites nommees en darija, BERT multilingue affine",
                "pytorch", "1.1.0", List.of("nlp", "ner", "transformers"), nadia, 4200);
        MlModel yolo = model("yolov8-traffic", "Detection de vehicules et de pietons sur des cameras de circulation",
                "pytorch", "3.0.2", List.of("vision", "detection"), omar, 9800);
        MlModel fraud = model("fraud-detect-lgbm", "Detection de fraude sur des transactions bancaires",
                "other", "1.0.4", List.of("tabular", "classification", "finance"), nadia, 1500);
        MlModel forecast = model("energy-forecast-lstm", "Prevision de la consommation electrique horaire (LSTM)",
                "tensorflow", "2.0.0", List.of("timeseries", "regression"), omar, 730);
        MlModel ocr = model("arabic-ocr-crnn", "Reconnaissance de texte arabe imprime (CRNN + CTC)",
                "tensorflow", "1.4.0", List.of("vision", "ocr", "nlp"), lea, 2600);
        MlModel reco = model("movie-reco-svd", "Recommandation de films par factorisation de matrices (SVD)",
                "sklearn", "0.9.0", List.of("recommendation", "tabular"), lea, 310);
        MlModel crop = model("crop-yield-xgb", "Prediction du rendement agricole a partir de donnees meteo et sol",
                "xgboost", "1.3.1", List.of("tabular", "regression", "agriculture"), nadia, 120);
        MlModel speech = model("wav2vec-amazigh", "Reconnaissance vocale de l'amazigh (wav2vec 2.0)",
                "pytorch", "0.2.0", List.of("speech", "transformers"), omar, 45);
        MlModel spam = model("sms-spam-nb", "Filtre anti-spam pour SMS (Naive Bayes multinomial)",
                "sklearn", "1.0.0", List.of("nlp", "classification"), lea, 5600);
        MlModel retina = model("retina-dr-efficientnet", "Depistage de la retinopathie diabetique (EfficientNet-B4)",
                "tensorflow", "1.0.0", List.of("vision", "classification", "health"), nadia, 880);
        // dates de publication etalees sur les 9 derniers mois : le tri par date et les filtres
        // publishedAfter / publishedBefore donnent ainsi des resultats parlants
        List<MlModel> devoir3 = List.of(bert, yolo, fraud, forecast, ocr, reco, crop, speech, spam, retina);
        java.time.Instant now = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        int[] daysAgo = {12, 40, 75, 101, 133, 160, 190, 215, 241, 270};
        for (int i = 0; i < devoir3.size(); i++) {
            devoir3.get(i).setPublishDate(now.minus(java.time.Duration.ofDays(daysAgo[i]).plusHours(3L * i)));
        }
        modelRepository.saveAll(devoir3);

        List<MlModel> early = modelRepository.findAll().stream()
                .filter(m -> List.of("resnet50-flowers", "churn-xgb", "darija-sentiment", "house-price-rf")
                        .contains(m.getName()))
                .toList();
        List<Evaluation> evals = new java.util.ArrayList<>(List.of(
                eval("f1", 0.91, "DarijaNER-test", "Bonnes performances sur les noms de lieux", bert, omar),
                eval("accuracy", 0.95, "DarijaNER-test", "Precision par jeton", bert, lea),
                eval("auc", 0.88, "UA-DETRAC", "mAP@0.5 converti en AUC par classe", yolo, nadia),
                eval("accuracy", 0.93, "UA-DETRAC", "Jeu de test officiel", yolo, lea),
                eval("auc", 0.97, "Transactions-2025", "Tres bon classement des fraudes", fraud, omar),
                eval("f1", 0.82, "Transactions-2025", "Classe minoritaire difficile", fraud, lea),
                eval("rmse", 12.4, "ONEE-horaire", "Erreur en MWh sur 2025", forecast, nadia),
                eval("mae", 8.9, "ONEE-horaire", "Erreur absolue moyenne en MWh", forecast, lea),
                eval("accuracy", 0.89, "KHATT", "Taux de reconnaissance par caractere", ocr, omar),
                eval("rmse", 0.87, "MovieLens-1M", "Note sur 5", reco, nadia),
                eval("mae", 0.69, "MovieLens-1M", "Note sur 5", reco, omar),
                eval("rmse", 0.42, "Souss-Massa-2024", "Rendement en tonnes par hectare", crop, lea),
                eval("accuracy", 0.78, "Tamazight-ASR", "Taux de mots corrects", speech, nadia),
                eval("f1", 0.96, "SMS-Spam-Collection", "Jeu de test 20 %", spam, omar),
                eval("accuracy", 0.98, "SMS-Spam-Collection", "Jeu de test 20 %", spam, nadia),
                eval("auc", 0.94, "EyePACS", "Detection des stades 2 a 4", retina, omar)));
        for (MlModel m : early) {
            switch (m.getName()) {
                case "resnet50-flowers" -> evals.add(eval("accuracy", 0.94, "Oxford-102", "Jeu de test officiel", m, nadia));
                case "churn-xgb" -> evals.add(eval("auc", 0.86, "Telco-Churn", "Validation croisee 5 plis", m, lea));
                case "darija-sentiment" -> evals.add(eval("f1", 0.79, "Darija-Tweets", "Trois classes", m, omar));
                case "house-price-rf" -> evals.add(eval("rmse", 0.31, "Casa-Immo-2025", "Prix en millions de dirhams", m, nadia));
                default -> { }
            }
        }
        // chaque evaluation est publiee quelques jours apres son modele (ni avant lui, ni dans le futur)
        for (int i = 0; i < evals.size(); i++) {
            Evaluation e = evals.get(i);
            java.time.Instant date = e.getModel().getPublishDate().plus(java.time.Duration.ofDays(2L + (i % 5) * 2L));
            e.setPublishDate(date.isAfter(now) ? now : date);
        }
        evaluationRepository.saveAll(evals);
        log.info("Donnees de demonstration du Devoir 3 inserees : 3 utilisateurs, 10 modeles, {} evaluations", evals.size());
    }

    private static Evaluation eval(String metric, double value, String dataset, String comment, MlModel m, User author) {
        Evaluation e = new Evaluation();
        e.setMetric(metric);
        e.setValue(value);
        e.setDatasetName(dataset);
        e.setComment(comment);
        e.setModel(m);
        e.setAuthor(author);
        return e;
    }

    private static User user(String title, String first, String last, String email, String org,
                             LocalDate birth, String phone, String picture, Location location) {
        User u = new User();
        u.setTitle(title);
        u.setFirstName(first);
        u.setLastName(last);
        u.setEmail(email);
        u.setOrganization(org);
        u.setDateOfBirth(birth);
        u.setPhone(phone);
        u.setPicture(picture);
        u.setLocation(location);
        return u;
    }

    private static MlModel model(String name, String desc, String framework, String version,
                                 List<String> tags, User owner, int downloads) {
        MlModel m = model(name, desc, framework, version, tags, owner);
        m.setDownloads(downloads);
        return m;
    }

    private static MlModel model(String name, String desc, String framework, String version,
                                 List<String> tags, User owner) {
        MlModel m = new MlModel();
        m.setName(name);
        m.setDescription(desc);
        m.setFramework(framework);
        m.setVersion(version);
        m.setArtifactUrl("https://storage.example.com/models/" + name + ".bin");
        m.setTags(tags);
        m.setOwner(owner);
        return m;
    }
}
