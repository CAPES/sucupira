package br.gov.capes.sucupira.pcn.relatoriopautactc.comparator;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.CamposRelatorioPautaCTCEnum;

public class CamposRelatorioPautaCTCEnumComparator implements Comparator<CamposRelatorioPautaCTCEnum> {

	private final static CamposRelatorioPautaCTCEnumComparator instancia = new CamposRelatorioPautaCTCEnumComparator();
	
	private CamposRelatorioPautaCTCEnumComparator() {
		
	}
	
	public static CamposRelatorioPautaCTCEnumComparator getInstancia() {
		return instancia;
	}
	
	@Override
	public int compare(CamposRelatorioPautaCTCEnum o1, CamposRelatorioPautaCTCEnum o2) {
		List<CamposRelatorioPautaCTCEnum> lista = Arrays.asList(CamposRelatorioPautaCTCEnum.values());
		return new Integer(lista.indexOf(o1)).compareTo(new Integer(lista.indexOf(o2)));
	}

}
