import java.time.LocalDate;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;
import static java.util.stream.Collectors.*;

/*
 * ===========================================================================
 *  EXERCICES STREAMS JAVA — 34 exercices + 2 questions de compréhension
 * ===========================================================================
 *  Mode d'emploi
 *   1. Colle ce fichier dans un projet Java 21 (IntelliJ : Exercices.java).
 *   2. Remplace chaque "return null; // TODO" par TA solution, en une seule
 *      chaîne de stream si possible (pas de boucle for).
 *   3. Lance main() : chaque exercice affiche OK ou KO avec le résultat attendu.
 *   4. Interdit : boucles for / while, variables modifiées dans un lambda.
 *
 *  Conseils
 *   - Écris d'abord la chaîne à voix haute : "je filtre..., je transforme..., je collecte...".
 *   - Les maps des résultats attendus sont triées (TreeMap) : demande-le au collector.
 *   - Les exercices 35 et 36 ne sont pas vérifiés automatiquement : réponds
 *     en commentaire, puis lance le code pour vérifier ta prédiction.
 * ===========================================================================
 */
public class Exercices {

    // =====================================================================
    // NIVEAU 1 — Les bases (30 min) : filter, map, sorted, distinct, limit, skip, flatMap, findFirst, *Match, reduce, count
    // =====================================================================

    /** Ex 1 — Filtrer
     *  Noms des employés du département "Backend", dans l'ordre de la liste.
     *  Méthodes : filter, map, toList
     */
    static List<String> ex1(List<Employee> employees) {
        return employees.stream()
                .filter(employee -> employee.dept().equals(String.valueOf("Backend")))
                .map(Employee::name)
                .toList()
                ; // TODO
    }

    /** Ex 2 — Transformer et trier
     *  Tous les noms en MAJUSCULES, triés par ordre alphabétique.
     *  Méthodes : map, sorted, toList
     */
    static List<String> ex2(List<Employee> employees) {

        return employees.stream()
                .map(Employee::name)
                .map(String::toUpperCase)
                .sorted(Comparator.naturalOrder())
                .toList(); // TODO
    }

    /** Ex 3 — Compter
     *  Nombre d'employés gagnant strictement plus de 80 000 $.
     *  Méthodes : filter, count
     */
    static long ex3(List<Employee> employees) {

        return employees.stream()
                .filter(e -> e.salary() > 80000)
                .count();
    }

    /** Ex 4 — Dédoublonner
     *  Liste des villes, sans doublon, triée.
     *  Méthodes : map, distinct, sorted
     */
    static List<String> ex4(List<Employee> employees) {

        return employees.stream()
                .map(Employee::city)
                .sorted()
                .distinct()
                .toList();
    }

    /** Ex 5 — Top 3
     *  Noms des 3 employés les mieux payés, du plus au moins payé.
     *  Méthodes : sorted(Comparator...reversed()), limit
     */
    static List<String> ex5(List<Employee> employees) {

        return employees.stream()
                .sorted(Comparator.comparing(Employee::salary).reversed())
                .limit(3)
                .map(Employee::name)
                .toList();
    }

    /** Ex 6 — Pagination
     *  Trie les employés du plus jeune au plus vieux, saute les 2 premiers et garde les 3 suivants (page 2 de taille 3, décalée). Renvoie leurs noms.
     *  Méthodes : sorted, skip, limit
     */
    static List<String> ex6(List<Employee> employees) {

        return employees.stream()
                .sorted(Comparator.comparing(Employee::age))
                .skip(2)
                .limit(3)
                .map(Employee::name)
                .toList();
    }

    /** Ex 7 — Aplatir
     *  Toutes les compétences de tous les employés, sans doublon, triées.
     *  Méthodes : flatMap, distinct, sorted
     */
    static List<String> ex7(List<Employee> employees) {

        return employees.stream()
                .flatMap(e -> e.skills().stream())
                .distinct()
                .sorted()
                .toList();
    }

    /** Ex 8 — Premier trouvé
     *  Nom du premier employé (dans l'ordre de la liste) qui habite à Québec, ou "aucun" s'il n'y en a pas.
     *  Méthodes : filter, findFirst, map, orElse
     */
    static String ex8(List<Employee> employees) {

        return employees.stream()
                .filter(e ->e.city().equals(String.valueOf("Québec")))
                .findFirst()
                .map(Employee::name)
                .orElse("aucun");
    }

    /** Ex 9 — Vérifications
     *  Une liste de 3 booléens : [quelqu'un a plus de 44 ans ?, tout le monde gagne au moins 60 000 $ ?, personne n'est au département "RH" ?].
     *  Méthodes : anyMatch, allMatch, noneMatch
     */
    static List<Boolean> ex9(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 10 — Réduire
     *  Masse salariale totale, en utilisant reduce (pas sum).
     *  Méthodes : map, reduce
     */
    static Double ex10(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 11 — Statistiques
     *  Min, max, moyenne, somme et nombre des salaires, en une seule passe.
     *  Méthodes : mapToDouble, summaryStatistics
     */
    static DoubleSummaryStatistics ex11(List<Employee> employees) {
        return null; // TODO
    }

    // =====================================================================
    // NIVEAU 2 — Collectors (30 min) : groupingBy, partitioningBy, toMap, joining, mapping
    // =====================================================================

    /** Ex 12 — Compter par groupe
     *  Nombre d'employés par département, map triée par clé.
     *  Méthodes : Collectors.groupingBy(clé, TreeMap::new, counting())
     */
    static Map<String, Long> ex12(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 13 — Moyenne par groupe
     *  Salaire moyen par département, map triée par clé.
     *  Méthodes : groupingBy + averagingDouble
     */
    static Map<String, Double> ex13(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 14 — Concaténer par groupe
     *  Par département (map triée), les noms séparés par ", " dans l'ordre de la liste.
     *  Méthodes : groupingBy + mapping + joining
     */
    static Map<String, String> ex14(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 15 — Partitionner
     *  Sépare les noms en deux : moins de 30 ans (true) et 30 ans ou plus (false).
     *  Méthodes : partitioningBy + mapping + toList
     */
    static Map<Boolean, List<String>> ex15(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 16 — Le meilleur de chaque groupe
     *  Par département (map triée), le nom de l'employé le mieux payé.
     *  Méthodes : groupingBy + collectingAndThen(maxBy(...), ...)
     */
    static Map<String, String> ex16(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 17 — toMap avec fusion
     *  Masse salariale par ville avec toMap (pas groupingBy), map triée par clé. Attention : plusieurs employés par ville !
     *  Méthodes : toMap(clé, valeur, fonctionDeFusion, TreeMap::new)
     */
    static Map<String, Double> ex17(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 18 — Fréquences
     *  Nombre d'employés par compétence, map triée par clé.
     *  Méthodes : flatMap + groupingBy(Function.identity(), ...)
     */
    static Map<String, Long> ex18(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 19 — Top 3 des compétences
     *  Les 3 compétences les plus fréquentes ; à égalité, ordre alphabétique.
     *  Méthodes : flatMap, groupingBy, entrySet().stream(), Map.Entry.comparingByValue()
     */
    static List<String> ex19(List<Employee> employees) {
        return null; // TODO
    }

    /** Ex 20 — Tri multicritère
     *  Employés triés par département (A→Z), puis salaire décroissant. Format "Dept:Nom".
     *  Méthodes : Comparator.comparing(...).thenComparing(..., Comparator.reverseOrder())
     */
    static List<String> ex20(List<Employee> employees) {
        return null; // TODO
    }

    // =====================================================================
    // NIVEAU 3 — Cas réels sur des commandes (30 min)
    // =====================================================================

    /** Ex 21 — Chiffre d'affaires
     *  Somme des totaux des commandes PAID.
     *  Méthodes : filter, mapToDouble(Order::total), sum
     */
    static double ex21(List<Order> orders) {
        return 0; // TODO
    }

    /** Ex 22 — CA par client
     *  Par client (map triée), la somme des commandes PAID.
     *  Méthodes : groupingBy + summingDouble
     */
    static Map<String, Double> ex22(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 23 — Quantités par catégorie
     *  Commandes PAID seulement : quantité totale vendue par catégorie de produit (map triée).
     *  Méthodes : flatMap sur les lignes, groupingBy + summingInt
     */
    static Map<String, Integer> ex23(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 24 — Produit star
     *  Commandes PAID : le produit qui rapporte le plus d'argent (somme des totaux de ligne).
     *  Méthodes : flatMap, groupingBy, entrySet().stream().max(...)
     */
    static String ex24(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 25 — CA par mois
     *  Commandes PAID : chiffre d'affaires par mois (java.time.Month), map triée par mois.
     *  Méthodes : groupingBy(o -> o.date().getMonth(), TreeMap::new, ...)
     */
    static Map<java.time.Month, Double> ex25(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 26 — Groupement imbriqué
     *  Par ville (triée) puis par statut (trié) : le nombre de commandes.
     *  Méthodes : groupingBy dans groupingBy
     */
    static Map<String, Map<String, Long>> ex26(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 27 — Rapport texte
     *  Les clients ayant au moins une commande PAID, sans doublon, triés, au format "[Alice, Bob]".
     *  Méthodes : distinct, sorted, joining(", ", "[", "]")
     */
    static String ex27(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 28 — Deux résultats en une passe
     *  Commandes PAID : texte "N commandes, panier moyen X" (X avec 2 décimales, point décimal : String.format(Locale.ROOT, "%.2f", x)).
     *  Méthodes : Collectors.teeing(counting(), averagingDouble(...), ...)
     */
    static String ex28(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 29 — Prendre tant que
     *  Commandes triées par date : les id tant que la date est en janvier ou février (arrêt au premier mois suivant).
     *  Méthodes : sorted, takeWhile (Java 9)
     */
    static List<Integer> ex29(List<Order> orders) {
        return null; // TODO
    }

    // =====================================================================
    // NIVEAU 4 — Bonus entreprise (15 min)
    // =====================================================================

    /** Ex 30 — Générer
     *  Les 10 premières puissances de 2 en partant de 1.
     *  Méthodes : Stream.iterate, limit
     */
    static List<Integer> ex30(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 31 — Flux de primitifs
     *  Les multiples de 3 entre 1 et 20 inclus.
     *  Méthodes : IntStream.rangeClosed, filter, boxed
     */
    static List<Integer> ex31(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 32 — Optional
     *  L'id de la première commande dont le total dépasse 1 000 $, dans un Optional.
     *  Méthodes : filter, map, findFirst
     */
    static Optional<Integer> ex32(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 33 — Ordre conservé
     *  Commandes non annulées : map id → total, dans l'ordre de la liste.
     *  Méthodes : toMap(..., ..., (a, b) -> a, LinkedHashMap::new)
     */
    static Map<Integer, Double> ex33(List<Order> orders) {
        return null; // TODO
    }

    /** Ex 34 — Collection choisie
     *  Tous les produits vendus (toutes commandes), sans doublon, dans un TreeSet. Observe où arrive "Écran" : pourquoi ?
     *  Méthodes : Collectors.toCollection(TreeSet::new)
     */
    static TreeSet<String> ex34(List<Order> orders) {
        return null; // TODO
    }

    // =====================================================================
    // QUESTIONS DE COMPRÉHENSION (réponds en commentaire, puis exécute)
    // =====================================================================

    /** Ex 35 — Évaluation paresseuse
     *  AVANT d'exécuter, écris dans quel ordre les lignes vont s'afficher.
     *  Combien de fois "filter" est-il affiché ? Pourquoi pas 12 ?
     *  Ta réponse :
     */
    static void ex35() {
        Optional<String> r = Data.EMPLOYEES.stream()
            .peek(e -> System.out.println("   filter  " + e.name()))
            .filter(e -> e.salary() > 100000)
            .peek(e -> System.out.println("   map     " + e.name()))
            .map(Employee::name)
            .findFirst();
        System.out.println("   résultat " + r.orElse("?"));
    }

    /** Ex 36 — Réutiliser un stream
     *  Que se passe-t-il à la 2e ligne ? Quelle exception, et pourquoi ?
     *  Comment corriger avec un Supplier<Stream<Employee>> ?
     *  Ta réponse :
     */
    static void ex36() {
        Stream<Employee> s = Data.EMPLOYEES.stream();
        System.out.println("   " + s.count());
        System.out.println("   " + s.count());
    }

    // =====================================================================
    // Vérification automatique (ne pas modifier)
    // =====================================================================
    private static int ok = 0, total = 0;

    private static void check(int n, Supplier<Object> actual, String expected) {
        total++;
        String got;
        try { got = String.valueOf(actual.get()); }
        catch (Exception e) { got = "EXCEPTION " + e; }
        if (got.equals(expected)) { ok++; System.out.println("Ex " + n + " OK"); }
        else System.out.println("Ex " + n + " KO\n   attendu : " + expected + "\n   obtenu  : " + got);
    }

    public static void main(String[] args) {
        var E = Data.EMPLOYEES; var O = Data.ORDERS;
        check(1, () -> ex1(E), "[Amina, Bruno, Emma, Inès, Karim]");
        check(2, () -> ex2(E), "[AMINA, BRUNO, CHLOÉ, DAVID, EMMA, FARID, GRACE, HUGO, INÈS, JULES, KARIM, LÉA]");
        check(3, () -> ex3(E), "6");
        check(4, () -> ex4(E), "[Montréal, Québec, Trois-Rivières]");
        check(5, () -> ex5(E), "[Emma, Karim, Hugo]");
        check(6, () -> ex6(E), "[Inès, Chloé, Bruno]");
        check(7, () -> ex7(E), "[Angular, Docker, Java, Kafka, Kubernetes, PostgreSQL, Python, React, Redis, SQL, Spark, Spring, Terraform, TypeScript]");
        check(8, () -> ex8(E), "David");
        check(9, () -> ex9(E), "[true, true, true]");
        check(10, () -> ex10(E), "993000.0");
        check(11, () -> ex11(E), "DoubleSummaryStatistics{count=12, sum=993000.000000, min=64000.000000, average=82750.000000, max=105000.000000}");
        check(12, () -> ex12(E), "{Backend=5, Data=3, DevOps=2, Frontend=2}");
        check(13, () -> ex13(E), "{Backend=89000.0, Data=81333.33333333333, DevOps=83500.0, Frontend=68500.0}");
        check(14, () -> ex14(E), "{Backend=Amina, Bruno, Emma, Inès, Karim, Data=Farid, Hugo, Léa, DevOps=David, Jules, Frontend=Chloé, Grace}");
        check(15, () -> ex15(E), "{false=[Amina, David, Emma, Farid, Hugo, Karim], true=[Bruno, Chloé, Grace, Inès, Jules, Léa]}");
        check(16, () -> ex16(E), "{Backend=Emma, Data=Hugo, DevOps=David, Frontend=Chloé}");
        check(17, () -> ex17(E), "{Montréal=460000.0, Québec=290000.0, Trois-Rivières=243000.0}");
        check(18, () -> ex18(E), "{Angular=1, Docker=2, Java=5, Kafka=4, Kubernetes=3, PostgreSQL=1, Python=3, React=1, Redis=1, SQL=2, Spark=2, Spring=4, Terraform=1, TypeScript=2}");
        check(19, () -> ex19(E), "[Java, Kafka, Spring]");
        check(20, () -> ex20(E), "[Backend:Emma, Backend:Karim, Backend:Amina, Backend:Bruno, Backend:Inès, Data:Hugo, Data:Farid, Data:Léa, DevOps:David, DevOps:Jules, Frontend:Chloé, Frontend:Grace]");
        check(21, () -> ex21(O), "4540.0");
        check(22, () -> ex22(O), "{Alice=2420.0, Bob=1680.0, Claire=325.0, David=115.0}");
        check(23, () -> ex23(O), "{Informatique=7, Livres=7, Mobilier=2}");
        check(24, () -> ex24(O), "Laptop");
        check(25, () -> ex25(O), "{JANUARY=1550.0, FEBRUARY=650.0, MARCH=2120.0, APRIL=220.0}");
        check(26, () -> ex26(O), "{Montréal={CANCELLED=1, PAID=4}, Québec={CANCELLED=1, PAID=1, PENDING=1}, Trois-Rivières={PAID=1, PENDING=1}}");
        check(27, () -> ex27(O), "[Alice, Bob, Claire, David]");
        check(28, () -> ex28(O), "6 commandes, panier moyen 756.67");
        check(29, () -> ex29(O), "[101, 102, 103, 104]");
        check(30, () -> ex30(O), "[1, 2, 4, 8, 16, 32, 64, 128, 256, 512]");
        check(31, () -> ex31(O), "[3, 6, 9, 12, 15, 18]");
        check(32, () -> ex32(O), "Optional[101]");
        check(33, () -> ex33(O), "{101=1550.0, 103=650.0, 104=170.0, 105=1680.0, 106=115.0, 107=325.0, 108=400.0, 109=220.0}");
        check(34, () -> ex34(O), "[Bureau, Casque, Chaise, Clavier, Lampe, Laptop, Livre Java, Livre Kafka, Livre Spring, Souris, Écran]");
        System.out.println("\nScore : " + ok + " / " + total);

        System.out.println("\nEx 35 :");
        ex35();
        System.out.println("\nEx 36 :");
        try { ex36(); } catch (Exception e) { System.out.println("   " + e); }
    }
}

// ===========================================================================
// Données (ne pas modifier)
// ===========================================================================

record Employee(int id, String name, String dept, String city, double salary, int age, List<String> skills) {}
record OrderLine(String product, String category, int quantity, double unitPrice) {
    double total() { return quantity * unitPrice; }
}
record Order(int id, String customer, String city, LocalDate date, String status, List<OrderLine> lines) {
    double total() { return lines.stream().mapToDouble(OrderLine::total).sum(); }
}

final class Data {
    static final List<Employee> EMPLOYEES = List.of(
        new Employee(1, "Amina",   "Backend",  "Montréal",      92000, 34, List.of("Java", "Spring", "Kafka")),
        new Employee(2, "Bruno",   "Backend",  "Trois-Rivières", 78000, 28, List.of("Java", "Spring", "PostgreSQL")),
        new Employee(3, "Chloé",   "Frontend", "Montréal",      71000, 26, List.of("Angular", "TypeScript")),
        new Employee(4, "David",   "DevOps",   "Québec",        88000, 41, List.of("Kubernetes", "Docker", "Terraform")),
        new Employee(5, "Emma",    "Backend",  "Québec",        105000, 45, List.of("Java", "Kafka", "Kubernetes")),
        new Employee(6, "Farid",   "Data",     "Montréal",      83000, 31, List.of("Python", "SQL", "Spark")),
        new Employee(7, "Grace",   "Frontend", "Trois-Rivières", 66000, 23, List.of("React", "TypeScript")),
        new Employee(8, "Hugo",    "Data",     "Québec",        97000, 38, List.of("Python", "Spark", "Kafka")),
        new Employee(9, "Inès",    "Backend",  "Montréal",      71000, 24, List.of("Java", "Spring")),
        new Employee(10, "Jules",  "DevOps",   "Montréal",      79000, 29, List.of("Docker", "Kubernetes")),
        new Employee(11, "Karim",  "Backend",  "Trois-Rivières", 99000, 39, List.of("Java", "Spring", "Kafka", "Redis")),
        new Employee(12, "Léa",    "Data",     "Montréal",      64000, 22, List.of("SQL", "Python"))
    );

    static final List<Order> ORDERS = List.of(
        new Order(101, "Alice",  "Montréal", LocalDate.of(2026, 1, 12), "PAID", List.of(
            new OrderLine("Laptop", "Informatique", 1, 1500), new OrderLine("Souris", "Informatique", 2, 25))),
        new Order(102, "Bob",    "Québec",   LocalDate.of(2026, 1, 20), "CANCELLED", List.of(
            new OrderLine("Écran", "Informatique", 2, 300))),
        new Order(103, "Alice",  "Montréal", LocalDate.of(2026, 2, 3),  "PAID", List.of(
            new OrderLine("Chaise", "Mobilier", 1, 250), new OrderLine("Bureau", "Mobilier", 1, 400))),
        new Order(104, "Claire", "Trois-Rivières", LocalDate.of(2026, 2, 14), "PENDING", List.of(
            new OrderLine("Clavier", "Informatique", 1, 80), new OrderLine("Lampe", "Mobilier", 2, 45))),
        new Order(105, "Bob",    "Québec",   LocalDate.of(2026, 3, 1),  "PAID", List.of(
            new OrderLine("Laptop", "Informatique", 1, 1500), new OrderLine("Livre Java", "Livres", 3, 60))),
        new Order(106, "David",  "Montréal", LocalDate.of(2026, 3, 9),  "PAID", List.of(
            new OrderLine("Livre Kafka", "Livres", 1, 55), new OrderLine("Livre Java", "Livres", 1, 60))),
        new Order(107, "Claire", "Trois-Rivières", LocalDate.of(2026, 3, 22), "PAID", List.of(
            new OrderLine("Écran", "Informatique", 1, 300), new OrderLine("Souris", "Informatique", 1, 25))),
        new Order(108, "Emma",   "Québec",   LocalDate.of(2026, 4, 2),  "PENDING", List.of(
            new OrderLine("Bureau", "Mobilier", 1, 400))),
        new Order(109, "Alice",  "Montréal", LocalDate.of(2026, 4, 18), "PAID", List.of(
            new OrderLine("Casque", "Informatique", 1, 120), new OrderLine("Livre Spring", "Livres", 2, 50))),
        new Order(110, "David",  "Montréal", LocalDate.of(2026, 4, 25), "CANCELLED", List.of(
            new OrderLine("Chaise", "Mobilier", 4, 250)))
    );
}
