package org.openflexo.technologyadapter.diagram.fml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import org.junit.BeforeClass;
import org.junit.Test;
import org.openflexo.foundation.fml.FMLCompilationUnit;
import org.openflexo.foundation.fml.FlexoConcept;
import org.openflexo.foundation.fml.parser.FMLCompilationUnitParser;
import org.openflexo.foundation.fml.rm.CompilationUnitResource;
import org.openflexo.foundation.test.OpenflexoTestCase;
import org.openflexo.technologyadapter.diagram.DiagramTechnologyAdapter;

/**
 * PAMELA-D-18: a text applied to a unit, as the FML editor does, keeps each concept as the concept of the same name, although another one is
 * very much alike. Otherwise the two concepts exchange their contents, and their instances follow the wrong one
 */
public class TestMergeKeepsConcepts extends OpenflexoTestCase {

	private static final String UNIT_URI = "http://openflexo.org/test/TestResourceCenter/TestControlledDiagramViewPoint.fml/TestVirtualModel.fml";

	private static CompilationUnitResource resource;

	@BeforeClass
	public static void setUpClass() {
		instanciateTestServiceManager(DiagramTechnologyAdapter.class);
		resource = serviceManager.getVirtualModelLibrary().getCompilationUnitResource(UNIT_URI);
		assertNotNull(resource);
	}

	private static void merge(String text) throws Exception {
		FMLCompilationUnit existing = resource.getCompilationUnit();
		FMLCompilationUnit parsed = new FMLCompilationUnitParser().parse(text, resource.getFactory(),
				modelSlotClasses -> resource.updateFMLModelFactory(modelSlotClasses), true);
		parsed.setResource(resource);
		existing.updateWith(parsed);
		existing.getTypingSpace().resolveUnresolvedTypes();
		existing.setResource(resource);
	}

	private static FlexoConcept concept(String name) {
		return resource.getCompilationUnit().getVirtualModel().getFlexoConcept(name);
	}

	private static String replace(String text, String regex, String replacement) {
		String returned = text.replaceFirst(regex, replacement);
		assertNotEquals("Not found: " + regex, text, returned);
		return returned;
	}

	@Test
	public void addingAPropertyKeepsTheConcepts() throws Exception {
		// Without its palette binding, which refers to TestConcept: following that reference used to match the concept beforehand
		String text = replace(resource.getCompilationUnit().getFMLPrettyPrint(), "(?s)\\s*paletteElementBindings=\\{.*?\\}\\s*,", "");
		merge(text);
		FlexoConcept concept = concept("TestConcept"), concept2 = concept("TestConcept2");
		assertNotNull(concept);
		assertNotNull(concept2);

		merge(replace(text, "concept TestConcept2 \\{", "concept TestConcept2 {\n\t\tString extra;"));

		assertSame(concept, concept("TestConcept"));
		assertSame(concept2, concept("TestConcept2"));
		assertEquals(1, concept.getDeclaredProperties().size());
		assertNotNull(concept2.getDeclaredProperty("extra"));

		merge(text);

		assertSame(concept, concept("TestConcept"));
		assertSame(concept2, concept("TestConcept2"));
		assertEquals(1, concept2.getDeclaredProperties().size());
	}
}
