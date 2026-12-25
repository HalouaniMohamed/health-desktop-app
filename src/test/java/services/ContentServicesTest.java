package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Category;
import entities.Commentaire;
import entities.JournalMood;
import entities.Mood;
import entities.Post;
import entities.Product;
import entities.RendezVous;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.BusinessException;

/**
 * The forum, the moods, the appointments and the shop lists.
 */
class ContentServicesTest extends DatabaseTest {

    private static final int DOCTOR = 2;

    private final PostService posts = new PostService();
    private final CommentaireService comments = new CommentaireService();
    private final CategoryService categories = new CategoryService();
    private final ProductService products = new ProductService();

    @Test
    void eachPartOfAPostIsInTheRightField() {
        posts.ajouter(new Post(PATIENT, "Sami", "the title", "the text"));

        Post saved = posts.afficherPostParId(PATIENT).get(1);

        assertEquals("Sami", saved.getNom_utilisateur());
        assertEquals("the title", saved.getDescription());
        assertEquals("the text", saved.getPublication());
    }

    /**
     * The first version had no WHERE here, so it changed the comments of everybody.
     */
    @Test
    void editingACommentChangesOnlyThisOne() {
        Commentaire mine = new Commentaire(PATIENT, 1, "Merci !");
        comments.ajouter(mine);

        mine.setReponse("Merci beaucoup !");
        comments.modifier(mine);

        List<Commentaire> all = comments.afficher();
        assertEquals("Évitez les écrans une heure avant de dormir.", all.get(0).getReponse());
        assertEquals("Merci beaucoup !", all.get(1).getReponse());
        assertEquals(PATIENT, all.get(1).getId_user());
        assertEquals(1, all.get(1).getCommentaires_id());
    }

    @Test
    void deletingAPostDeletesItsComments() {
        posts.supprimer(posts.afficher().get(0));

        assertTrue(comments.afficher().isEmpty());
        assertFalse(posts.exists(1));
    }

    @Test
    void likesAreCounted() {
        Post post = posts.afficher().get(0);
        posts.like(post);
        posts.dislike(post);

        assertEquals(3, posts.afficher().get(0).getLikes());
        assertEquals(1, posts.afficher().get(0).getDislike());
        assertEquals(1, posts.afficher().get(0).getCommentaires().size());
    }

    /**
     * The first version showed the moods of all the patients to everybody.
     */
    @Test
    void moodsAndJournalArePrivate() {
        MoodService moods = new MoodService();
        JournalService journal = new JournalService();
        assertEquals(2, moods.afficherMood(PATIENT).size());
        assertEquals("Calme", journal.afficherJournal(PATIENT).get(0).getMood().getMood());
        assertTrue(moods.afficherMood(DOCTOR).isEmpty());
        assertTrue(journal.afficherJournal(DOCTOR).isEmpty());

        Mood stolen = moods.afficherMood(PATIENT).get(0);
        stolen.setUser_id(DOCTOR);
        moods.supprimerMood(stolen);
        assertEquals(2, moods.afficherMood(PATIENT).size());
    }

    @Test
    void aMoodCanBeChangedAndPutInTheJournal() {
        MoodService moods = new MoodService();
        JournalService journal = new JournalService();
        Mood mood = moods.afficherMood(PATIENT).get(1);
        mood.setMood("Plus calme");
        moods.modifierMood(mood);
        journal.ajouterJournal(new JournalMood(PATIENT, mood));

        JournalMood last = journal.afficherJournal(PATIENT).get(1);
        assertEquals("Plus calme", last.getMood().getMood());
        assertEquals(mood.getId(), last.getMood().getId());

        journal.supprimerJournal(last);
        assertEquals(1, journal.afficherJournal(PATIENT).size());
    }

    @Test
    void anAppointmentCanBeMovedToAnotherDate() {
        RendezVousService service = new RendezVousService();
        RendezVous rv = new RendezVous("Ayari", "Leila", "Stress", "Suivi", LocalDate.now(), 1, 1);
        service.ajouter(rv);

        rv.setDate_rv(LocalDate.now().plusDays(30));
        service.modifier(rv);

        List<RendezVous> all = service.getListeRendezVous();
        assertEquals(LocalDate.now().plusDays(30), all.get(all.size() - 1).getDate_rv());
        assertEquals(Map.of("Cabinet du Lac", 2, "Cabinet Ennasr", 1),
                new CabinetService().countRendezVousByCabinet());

        service.supprimer(rv.getId());
        assertEquals(2, service.getListeRendezVous().size());
    }

    /**
     * The first version refused to save a category or a product without changing
     * its name: it found its own name in the table.
     */
    @Test
    void aNameIsTakenOnlyByAnotherRow() {
        Category books = categories.getAllCategories().get(0);
        assertFalse(categories.nameTaken("Livres", books.getId()));
        assertTrue(categories.nameTaken("Livres", null));

        Product first = products.getAllProducts().get(0);
        assertFalse(products.nameTaken(first.getName(), first.getId()));
        assertTrue(products.nameTaken(first.getName(), null));
    }

    @Test
    void aCategoryWithProductsCannotBeDeleted() {
        Category books = categories.getAllCategories().get(0);
        assertThrows(BusinessException.class, () -> categories.delete(books));

        Category empty = new Category("Vide", "");
        categories.add(empty);
        categories.delete(empty);
        assertEquals(2, categories.getAllCategories().size());
    }

    @Test
    void aProductInAnOrderCannotBeDeleted() {
        List<Product> all = products.getAllProducts();
        assertThrows(BusinessException.class, () -> products.delete(all.get(1)));
        products.delete(all.get(0));
        assertEquals(3, products.getAllProducts().size());
    }

    @Test
    void aProductKeepsItsOwnDescription() {
        Product product = products.getAllProducts().get(0);
        product.setPrice(new BigDecimal("0.10"));
        products.update(product);

        Product saved = products.getAllProducts().get(0);
        assertEquals(new BigDecimal("0.10"), saved.getPrice());
        assertEquals("Un carnet pour écrire chaque jour", saved.getDescription());
        assertEquals("Livres sur le bien-être", saved.getCategory().getDescription());
    }

    @Test
    void placesAreCountedForEachEvent() {
        assertEquals(Map.of("Atelier respiration", 0, "Groupe de parole", 3),
                new EvenementsService().countPlacesByEvent());
    }
}
