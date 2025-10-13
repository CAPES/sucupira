package br.gov.capes.sucupira.pcn.relatoriogeral.comparator;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.CamposRelatorioGeralPropostaEnum;

public class CamposRelatorioGeralPropostaEnumComparator implements Comparator<CamposRelatorioGeralPropostaEnum> {

	private final static CamposRelatorioGeralPropostaEnumComparator instancia = new CamposRelatorioGeralPropostaEnumComparator();
	
	private CamposRelatorioGeralPropostaEnumComparator() {
		
	}
	
	public static CamposRelatorioGeralPropostaEnumComparator getInstancia() {
		return instancia;
	}
	
	@Override
	public int compare(CamposRelatorioGeralPropostaEnum o1, CamposRelatorioGeralPropostaEnum o2) {
		List<CamposRelatorioGeralPropostaEnum> lista = Arrays.asList(CamposRelatorioGeralPropostaEnum.values());
		return new Integer(lista.indexOf(o1)).compareTo(new Integer(lista.indexOf(o2)));
	}

}
