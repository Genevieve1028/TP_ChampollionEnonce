package champollion;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
		
	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");		
	}
	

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
	public void testHeuresPrevuesAvecConversionsEtArrondi() {
		untel.ajouteEnseignement(uml, 1, 0, 1);
		assertEquals(2, untel.heuresPrevuesPourUE(uml));
		assertEquals(2, untel.heuresPrevues());

		untel.ajouteEnseignement(java, 0, 0, 1);
		assertEquals(3, untel.heuresPrevues());
		assertEquals(1, untel.heuresPrevuesPourUE(java));
		assertEquals(0, untel.heuresPrevuesPourUE(new UE("UE inconnue")));
	}

	@Test
	public void testAjouteInterventionRespecteVolumesPrevus() {
		untel.ajouteEnseignement(uml, 10, 10, 10);
		untel.ajouteEnseignement(java, 0, 0, 2);
		Date date = new Date();

		untel.ajouteIntervention(new Intervention(uml, TypeIntervention.CM, date, 8, "A101", 10));
		untel.ajouteIntervention(new Intervention(uml, TypeIntervention.TD, date, 10, "A102", 4));
		untel.ajouteIntervention(new Intervention(java, TypeIntervention.TP, date, 14, "A103", 2));

		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.CM));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(new UE("UE inconnue"), TypeIntervention.TD));
	}

	@Test
	public void testAjouteInterventionDepasseVolumePrevu() {
		untel.ajouteEnseignement(uml, 2, 3, 4);
		Date date = new Date();

		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(
						new Intervention(uml, TypeIntervention.CM, date, 8, "A101", 3)));
		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(
						new Intervention(uml, TypeIntervention.TD, date, 10, "A102", 4)));
		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(
						new Intervention(uml, TypeIntervention.TP, date, 14, "A103", 5)));
	}

	@Test
	public void testSousService() {
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.sousService());

		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.sousService());
	}

	@Test
	public void testServicePrevuEtIntervention() {
		ServicePrevu service = new ServicePrevu(1, 2, 3);
		assertEquals(1, service.getVolumeCM());
		assertEquals(2, service.getVolumeTD());
		assertEquals(3, service.getVolumeTP());
		assertEquals(1, service.getVolume(TypeIntervention.CM));
		assertEquals(2, service.getVolume(TypeIntervention.TD));
		assertEquals(3, service.getVolume(TypeIntervention.TP));

		Date date = new Date(1_000L);
		Intervention intervention = new Intervention(uml, TypeIntervention.TD, date, 9, "B201", 2);
		assertSame(uml, intervention.getUE());
		assertEquals(TypeIntervention.TD, intervention.getType());
		assertEquals(date, intervention.getDate());
		assertEquals(9, intervention.getHeure());
		assertEquals("B201", intervention.getSalle());
		assertEquals(2, intervention.getDuree());
		assertThrows(IllegalArgumentException.class, () -> new ServicePrevu(-1, 0, 0));
	}
	
}
