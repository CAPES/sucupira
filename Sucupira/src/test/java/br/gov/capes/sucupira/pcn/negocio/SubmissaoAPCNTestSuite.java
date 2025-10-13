package br.gov.capes.sucupira.pcn.negocio;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

@RunWith(Suite.class)
@SuiteClasses({ ProcessadorPropostaCursoTest.class, ProcessadorPropostaDocenteTest.class,
		ProcessadorPropostaIesTest.class })
public class SubmissaoAPCNTestSuite {

}
