package br.gov.capes.sucupira.pcn.relatoriopautactc.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.gov.capes.sucupira.pcn.relatoriopautactc.comparator.CamposRelatorioPautaCTCEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.AgrupadoresCamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.CamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TipoOperacaoReflexaoRelatorioPautaCTCEnum;

/**
 * Representa o objeto para a disponibilização do agrupador e sua opção de seleção 
 */
public class AgrupadorRelatorioPautaCTCDTO implements Serializable {

	private static final long serialVersionUID = 6128701207467145444L;

	private AgrupadoresCamposRelatorioPautaCTCEnum agrupador;
	
	private Boolean selecionado;

	public AgrupadoresCamposRelatorioPautaCTCEnum getAgrupador() {
		return agrupador;
	}

	public void setAgrupador(AgrupadoresCamposRelatorioPautaCTCEnum agrupador) {
		this.agrupador = agrupador;
	}

	public Boolean getSelecionado() {
		return selecionado;
	}

	public void setSelecionado(Boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public String getTooltip() {
		StringBuilder s = new StringBuilder();
		
		s.append("<div style=\"font-size: 12px;\">");
		s.append("<b>Os campos deste agrupador são:</b>");
    	
		s.append("<ul>");

		Set<CamposRelatorioPautaCTCEnum> campos = new HashSet<>();
		for (CamposRelatorioPautaCTCEnum campo : getAgrupador().getCampos()) {
			if (!TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET.equals(campo.getTipoOperacao())
					&& campo.getTabelaReferente() != null) {
				campos.add(campo);
			}
		}
		List<CamposRelatorioPautaCTCEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioPautaCTCEnumComparator.getInstancia());
        
		for (CamposRelatorioPautaCTCEnum campo : retorno) {
			s.append("<li>" + campo.getNomeColuna() + "</li>");
		}
		
        s.append("</ul>"); 
        s.append("</div>");
		
		return s.toString();
	}
	
}
