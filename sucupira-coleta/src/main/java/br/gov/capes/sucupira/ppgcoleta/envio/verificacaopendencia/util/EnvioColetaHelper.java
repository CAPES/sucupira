package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import java.util.Date;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;

/**
 * Entidade helper responsável pelo auxílio de envio de dados do coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class EnvioColetaHelper {
	
	/**
	 * Verifica se há pendência entre as entidades de discente, docente, participante externo ou pós-doc
	 * 
	 * @param mapa
	 * @param idTipoMapa
	 * @param idPessoa
	 * @param idTipoPessa
	 * @param inicioPessoa
	 * @param fimPessoa
	 * @param pendencias
	 * @param info
	 */
	public static void verificaDiscenteDocenteParticipantePosDoc(Map<Pessoa, List<Pair<Date, Date>>> mapa, long idTipoMapa,
															Pessoa pessoa, long idTipoPessa, 
															Date inicioPessoa, Date fimPessoa, 
															Pendencia pendencia,
															CalendarioColetaDados calendario){

		String tipoPessoaMapa = TipoRelacionamentoPessoa.getTipoDescricao(idTipoMapa).toLowerCase();
		String tipoPessoa = TipoRelacionamentoPessoa.getTipoDescricao(idTipoPessa).toLowerCase();
		
		if(mapa.containsKey(pessoa)){
			
			for(Pair<Date, Date> pair : mapa.get(pessoa)){
				
				Date dtFim = pair.getSecond() != null ? pair.getSecond() : CalendarUtil.criarData(31, 12, calendario.getAnoBase());
				
				if(checkPeriodosConcomitantes(inicioPessoa, fimPessoa, pair.getFirst(), dtFim)){
					
					if ((idTipoMapa == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO || idTipoMapa == TipoRelacionamentoPessoa.TIPO_DOCENCIA) && 
					   (idTipoPessa == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO || idTipoPessa == TipoRelacionamentoPessoa.TIPO_DOCENCIA)){
							pendencia.addMensagemErro("O "+tipoPessoa+" possui associação de "+tipoPessoaMapa+" ativo no programa. "
									+ "Os períodos de vinculação não podem ser coincidentes.");
					}else
						pendencia.addMensagemAviso("O "+tipoPessoa+" possui associação de "+tipoPessoaMapa+" ativo no programa.");
					
					break;
				}
			}
		}
	}

	/**
	 * Verifica se os períodos são concomitantes
	 * 
	 * @param dtInicialPessoa
	 * @param dtFinalPessoa
	 * @param dtInicial
	 * @param dtFinal
	 * @return
	 */
	public static boolean checkPeriodosConcomitantes(Date dtInicialPessoa, Date dtFinalPessoa, Date dtInicial, Date dtFinal) {

		if(dtFinalPessoa != null){
			return CalendarUtil.isConcomitante(dtInicialPessoa, dtFinalPessoa, dtInicial, dtFinal);
		}else{
			return ( dtInicialPessoa.before(dtInicial) || CalendarUtil.isContidoPeriodo(dtInicialPessoa, dtInicial, dtFinal) );
		}
	}
	
}
