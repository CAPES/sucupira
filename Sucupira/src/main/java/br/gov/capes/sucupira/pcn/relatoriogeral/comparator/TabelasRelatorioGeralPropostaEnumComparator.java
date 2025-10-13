package br.gov.capes.sucupira.pcn.relatoriogeral.comparator;

import java.util.Comparator;

import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TabelasRelatorioGeralPropostaEnum;

public class TabelasRelatorioGeralPropostaEnumComparator implements Comparator<TabelasRelatorioGeralPropostaEnum> {

	private final static TabelasRelatorioGeralPropostaEnumComparator instancia = new TabelasRelatorioGeralPropostaEnumComparator();
	
	private TabelasRelatorioGeralPropostaEnumComparator() {
		
	}
	
	public static TabelasRelatorioGeralPropostaEnumComparator getInstancia() {
		return instancia;
	}
	
	@Override
	public int compare(TabelasRelatorioGeralPropostaEnum o1, TabelasRelatorioGeralPropostaEnum o2) {
		return o1.getOrdem().compareTo(o2.getOrdem());
	}

}
