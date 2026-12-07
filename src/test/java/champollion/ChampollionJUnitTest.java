package champollion;

import java.util.Date;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B105", 30);
	}

	/** Petit utilitaire pour créer une intervention de untel */
	private Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(salle, ue, untel, new Date(), duree, 8, type);
	}

	// ---------- heuresPrevues / heuresPrevuesPourUE / ajouteEnseignement ----------

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
                        "Un nouvel enseignant doit avoir 0 heures prévues");
	}

	@Test
	public void testAjouteHeures() {
		// 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
		untel.ajouteEnseignement(uml, 0, 20, 0);

		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	@Test
	public void testEquivalentTD() {
		// 10h CM = 15h eq TD, 10h TD = 10h, 20h TP = 15h -> 40h
		untel.ajouteEnseignement(uml, 10, 10, 20);
		assertEquals(40, untel.heuresPrevuesPourUE(uml), "1h CM = 1,5h TD et 1h TP = 0,75h TD");
	}

	@Test
	public void testHeuresPrevuesPlusieursUE() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		untel.ajouteEnseignement(java, 2, 0, 0);
		assertEquals(10 + 3, untel.heuresPrevues(), "Le total doit cumuler toutes les UE");
	}

	@Test
	public void testArrondi() {
		// 1h TP = 0,75 -> arrondi à 1
		untel.ajouteEnseignement(uml, 0, 0, 1);
		assertEquals(1, untel.heuresPrevuesPourUE(uml), "0,75 doit être arrondi à 1");
		// 2h TP = 1,5 -> arrondi à 2
		untel.ajouteEnseignement(java, 0, 0, 2);
		assertEquals(2, untel.heuresPrevuesPourUE(java), "1,5 doit être arrondi à 2");
		// total = 0,75 + 1,5 = 2,25 -> arrondi à 2 (on arrondit le total, pas chaque UE)
		assertEquals(2, untel.heuresPrevues(), "2,25 doit être arrondi à 2");
	}

	@Test
	public void testHeuresPrevuesPourUENonEnseignee() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertEquals(0, untel.heuresPrevuesPourUE(java),
				"Aucune heure prévue dans une UE où l'enseignant n'intervient pas");
	}

	@Test
	public void testVolumesNegatifsInterdits() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, 0, -1));
		assertEquals(0, untel.heuresPrevues(), "Un ajout refusé ne doit rien modifier");
	}

	@Test
	public void testGetEnseignements() {
		untel.ajouteEnseignement(uml, 1, 2, 3);
		untel.ajouteEnseignement(uml, 1, 1, 1);
		assertEquals(1, untel.getEnseignements().size(), "Un seul service prévu par UE");
		ServicePrevu s = untel.getEnseignements().get(0);
		assertSame(uml, s.getUe());
		assertSame(untel, s.getEnseignant());
		assertEquals(2, s.getVolumeCM());
		assertEquals(3, s.getVolumeTD());
		assertEquals(4, s.getVolumeTP());
	}

	// ---------- enSousService ----------

	@Test
	public void testEnSousService() {
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService(), "191h < 192h : sous-service");
	}

	@Test
	public void testPasEnSousService() {
		untel.ajouteEnseignement(uml, 0, 192, 0);
		assertFalse(untel.enSousService(), "192h : pas de sous-service");
	}

	// ---------- ajouteIntervention / resteAPlanifier ----------

	@Test
	public void testResteAPlanifierSansIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
	}

	@Test
	public void testResteAPlanifierUENonEnseignee() {
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TD));
	}

	@Test
	public void testAjouteIntervention() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = intervention(uml, TypeIntervention.TD, 2);
		untel.ajouteIntervention(i);
		assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.TD), "Il reste 10 - 2 = 8h");
		assertEquals(1, untel.getInterventionsPlanifiees().size());
		assertSame(i, untel.getInterventionsPlanifiees().get(0));
	}

	@Test
	public void testResteAPlanifierFiltreUEetType() {
		untel.ajouteEnseignement(uml, 10, 10, 0);
		untel.ajouteEnseignement(java, 0, 10, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2));   // même UE, autre type
		untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 4));  // autre UE, même type
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));   // la bonne
		assertEquals(7, untel.resteAPlanifier(uml, TypeIntervention.TD),
				"Seules les interventions de la même UE et du même type comptent");
	}

	@Test
	public void testInterventionAnnuleeNeComptePas() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = intervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(i);
		i.setAnnulee(true);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD),
				"Une intervention annulée ne consomme pas le service prévu");
	}

	@Test
	public void testPlanifierExactementLeServicePrevu() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testDepassementServicePrevu() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		assertThrows(IllegalStateException.class,
				() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2)),
				"On ne peut pas planifier plus que le service prévu");
		assertEquals(1, untel.getInterventionsPlanifiees().size(), "L'intervention refusée n'est pas ajoutée");
	}

	@Test
	public void testInterventionDansUENonPrevue() {
		assertThrows(IllegalStateException.class,
				() -> untel.ajouteIntervention(intervention(java, TypeIntervention.CM, 1)),
				"Pas d'intervention dans une UE absente du service prévu");
	}

	@Test
	public void testInterventionDUnAutreEnseignant() {
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = new Intervention(salle, uml, autre, new Date(), 2, 8, TypeIntervention.TD);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(i));
	}
}
