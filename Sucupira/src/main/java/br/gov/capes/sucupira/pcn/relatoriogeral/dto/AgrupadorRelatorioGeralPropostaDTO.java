package br.gov.capes.sucupira.pcn.relatoriogeral.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.gov.capes.sucupira.pcn.relatoriogeral.comparator.CamposRelatorioGeralPropostaEnumComparator;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.AgrupadoresCamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.CamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TipoOperacaoReflexaoRelatorioGeralPropostaEnum;

/**
 * Representa o objeto para a disponibilização do agrupador e sua opção de seleção 
 * 
 * @author Cayo Prado
 *
 */
public class AgrupadorRelatorioGeralPropostaDTO implements Serializable {

	private static final long serialVersionUID = -4003103041927294280L;

	private AgrupadoresCamposRelatorioGeralPropostaEnum agrupador;
	
	private Boolean selecionado;

	public AgrupadoresCamposRelatorioGeralPropostaEnum getAgrupador() {
		return agrupador;
	}

	public void setAgrupador(AgrupadoresCamposRelatorioGeralPropostaEnum agrupador) {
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

		Set<CamposRelatorioGeralPropostaEnum> campos = new HashSet<>();
		for (CamposRelatorioGeralPropostaEnum campo : getAgrupador().getCampos()) {
			if (!TipoOperacaoReflexaoRelatorioGeralPropostaEnum.SET.equals(campo.getTipoOperacao())
					&& campo.getTabelaReferente() != null) {
				campos.add(campo);
			}
		}
		List<CamposRelatorioGeralPropostaEnum> retorno = new ArrayList<>(campos);
		Collections.sort(retorno, CamposRelatorioGeralPropostaEnumComparator.getInstancia());
        
		for (CamposRelatorioGeralPropostaEnum campo : retorno) {
			s.append("<li>" + campo.getNomeColuna() + "</li>");
		}
		
        s.append("</ul>"); 
        s.append("</div>");
		
		return s.toString();
	}
	
}
