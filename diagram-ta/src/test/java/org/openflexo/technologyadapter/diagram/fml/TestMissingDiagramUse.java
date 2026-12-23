package org.openflexo.technologyadapter.diagram.fml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;
import org.openflexo.foundation.fml.FMLCompilationUnit;
import org.openflexo.foundation.fml.FMLModelFactory;
import org.openflexo.foundation.fml.FlexoBehaviour;
import org.openflexo.foundation.fml.UnresolvedBehaviour;
import org.openflexo.foundation.fml.parser.FMLCompilationUnitParser;
import org.openflexo.foundation.test.parser.FMLParserTestCase;
import org.openflexo.pamela.validation.ValidationModel;
import org.openflexo.technologyadapter.diagram.DiagramTechnologyAdapter;

/**
 * CORE-D-119: a behaviour of the diagram technology in a unit that does not declare its {@code use}: the validation gives the declaration to
 * write
 */
public class TestMissingDiagramUse extends FMLParserTestCase {

	@BeforeClass
	public static void setUpClass() {
		instanciateTestServiceManager(DiagramTechnologyAdapter.class);
	}

	private static FlexoBehaviour behaviour(String use) throws Exception {
		FMLCompilationUnit unit = new FMLCompilationUnitParser().parse(
				use + "@URI(\"http://openflexo.org/test/CORE-D-119/Diagram.fml\")\nmodel Diagram {\n  String name;\n"
						+ "  void foo() with DropScheme() {\n    name = \"x\";\n  }\n}\n",
				new FMLModelFactory(null, serviceManager), modelSlotClasses -> null, true);
		return unit.getVirtualModel().getDeclaredFlexoBehaviours().stream().filter(b -> "foo".equals(b.getName())).findFirst().get();
	}

	@Test
	public void theDeclarationToWriteIsGiven() throws Exception {
		FlexoBehaviour foo = behaviour("use org.openflexo.foundation.fml.rt.FMLRTModelSlot as FMLRT;\n");
		assertTrue(foo.getClass().getName(), foo instanceof UnresolvedBehaviour);
		String declaration = ((UnresolvedBehaviour) foo).getMissingUseDeclaration();
		// Two model slots of the technology have the behaviour: the first one by name
		assertEquals("use org.openflexo.technologyadapter.diagram.FreeDiagramModelSlot as DIAGRAM;", declaration);
		ValidationModel validationModel = serviceManager.getVirtualModelLibrary().getFMLValidationModel();
		assertTrue(validationModel.validate(foo).getAllErrors().stream().map(validationModel::localizedIssueMessage)
				.anyMatch(message -> message.contains("DropScheme") && message.contains(declaration)));

		assertTrue(behaviour(declaration + "\n") instanceof DropScheme);
	}

	/** The other model slot of the technology has the behaviour too: no use is missing */
	@Test
	public void anyModelSlotOfTheTechnologyWillDo() throws Exception {
		assertTrue(behaviour("use org.openflexo.technologyadapter.diagram.TypedDiagramModelSlot as D;\n") instanceof DropScheme);
	}
}
