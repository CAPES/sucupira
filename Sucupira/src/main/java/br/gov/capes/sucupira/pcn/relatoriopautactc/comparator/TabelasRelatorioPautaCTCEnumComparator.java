package br.gov.capes.sucupira.pcn.relatoriopautactc.comparator;

import java.util.Comparator;

import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TabelasRelatorioPautaCTCEnum;

public class TabelasRelatorioPautaCTCEnumComparator implements Comparator<TabelasRelatorioPautaCTCEnum> {

	private final static TabelasRelatorioPautaCTCEnumComparator instancia = new TabelasRelatorioPautaCTCEnumComparator();
	
	private TabelasRelatorioPautaCTCEnumComparator() {
		
	}
	
	public static TabelasRelatorioPautaCTCEnumComparator getInstancia() {
		return instancia;
	}
	
	@Override
	public int compare(TabelasRelatorioPautaCTCEnum o1, TabelasRelatorioPautaCTCEnum o2) {
		return o1.getOrdem().compareTo(o2.getOrdem());
	}

}
