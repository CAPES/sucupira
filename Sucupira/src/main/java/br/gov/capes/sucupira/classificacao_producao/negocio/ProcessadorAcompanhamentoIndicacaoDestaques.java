package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.AcompanhamentoIndicacaoDestaquesDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.AcompanhamentoIndicacaoDestaquesDto;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorAcompanhamentoIndicacaoDestaques extends ProcessadorSucupira {

	@Inject
	private AcompanhamentoIndicacaoDestaquesDao acompanhamentoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoDao;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;


	
	@SuppressWarnings("unused")
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioAcompanhamentoIndicacaoDestaquesXls(long eventoId, List<Long> areasId, long iesId, long programaId, long tipoEventoId) throws NegocioException, IOException {
		
		List<String[]> linhas = new ArrayList<>();
		List<String> head = new ArrayList<>();
		List<AcompanhamentoIndicacaoDestaquesDto> res = new ArrayList<>();

		CollectionUtil.addAll(head, "TIPO DE EVENTO", "EVENTO", "ÁREA AVALIAÇÃO", 
				tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO ? "NOME EGRESSO" : "TÍTULO PRODUÇÃO/TCC", "IES", "CÓDIGO PPG", "PROGRAMA", "NÍVEL/MODALIDADE");
		
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE)
			head.add("DESTAQUE PARA O DOCENTE");
		
		CollectionUtil.addAll(head, "DESTAQUE EM OUTRO EVENTO?", "TÍTULO DO EVENTO", "ANO DA PRODUÇÃO");
		linhas.add(head.toArray(new String[]{}));
		
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			res = acompanhamentoDao.findDestaquesEgressoByAreaAvaliacao(areasId, eventoId, iesId, programaId, null);
		else
			res = acompanhamentoDao.findDestaquesProducaoByAreaAvaliacao(areasId, eventoId, iesId, programaId, null);
		
		if(res.isEmpty())
			throw new NegocioException(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE) {
			for(AcompanhamentoIndicacaoDestaquesDto dto : res) {
				linhas.add(new String[]{
						dto.getNomeTipoEvento(),
						dto.getNomeEvento(),
						dto.getNomeAreaAvaliacao(),
						dto.getNomeEgressoOuProducao(),
						dto.getNomeIes() + " (" + dto.getSiglaIes() + ")",
						dto.getCodigoPPG(),
						dto.getNomePPG(),
						dto.getNivel() + "-" + dto.getModalidade(),
						dto.getNomeDocente(),
						dto.getNomeOutrosEventos() != null ? "Sim" : "Não",
						dto.getNomeOutrosEventos()
				});
			}
		} else {
			for(AcompanhamentoIndicacaoDestaquesDto dto : res) {
				linhas.add(new String[]{
						dto.getNomeTipoEvento(),
						dto.getNomeEvento(),
						dto.getNomeAreaAvaliacao(),
						dto.getNomeEgressoOuProducao(),
						dto.getNomeIes() + " (" + dto.getSiglaIes() + ")",
						dto.getCodigoPPG(),
						dto.getNomePPG(),
						dto.getNivel() + "-" + dto.getModalidade(),
						dto.getNomeOutrosEventos() != null ? "Sim" : "Não",
						dto.getNomeOutrosEventos() 
				});
			}
		}
		
		SucupiraTempFile xls = XlsUtil.gerarXLSFile(linhas, "indicacao_destaques");
		
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	/**
	 * Responsável por realizar a chamada da consulta de listar produções intelectuais, trabalhos de conclusão e egressos destacados nos eventos.
	 * Redmine https://redmine.capes.gov.br/issues/64621
	 * 
	 * */
	@SuppressWarnings("unused")
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioIndicacaoDestaquesXlsPorPeriodoAvaliacao(List<Long> programasIdsList, long periodoAvaliacaoId) throws NegocioException, IOException {

		List<String> head = new ArrayList<>();

		List<EventoIndicacaoDestaque> eventosIndicacaoDestaque;

		SucupiraTempFile xls = null;
		Map<String, Collection<String[]>> linhasComAbas = new LinkedHashMap<String, Collection<String[]>>();


		eventosIndicacaoDestaque  = dao.findGeral(null,0, 0,0, 0,null);
		for (EventoIndicacaoDestaque eventoIndicacaoDestaque : eventosIndicacaoDestaque) {
			List<String[]> linhas = new ArrayList<>();
			List<AcompanhamentoIndicacaoDestaquesDto> res = new ArrayList<>();

			CollectionUtil.addAll(head, "TIPO DE EVENTO", "EVENTO", "ÁREA AVALIAÇÃO", 
					eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO ? "NOME EGRESSO" : "TÍTULO PRODUÇÃO/TCC", "IES", "CÓDIGO PPG", "PROGRAMA", "NÍVEL/MODALIDADE");

			if (eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE)
				CollectionUtil.addAll(head, "DESTAQUE PARA O DOCENTE");

			CollectionUtil.addAll(head, "DESTAQUE EM OUTRO EVENTO?", "TÍTULO DO EVENTO", "ANO DA PRODUÇÃO");
			linhas.add(head.toArray(new String[]{}));
			
			List<EventoIndicacaoSubtipo> subTipo = dao.findEventoIndicacaoSubtipoByEventoIndicacaoId(eventoIndicacaoDestaque.getId());
			eventoIndicacaoDestaque.setSubtipos(subTipo);
			
			if(eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE)
			head.add("DESTAQUE PARA O DOCENTE");
			
			res.addAll(acompanhamentoDao.findDestaquesEgressoByPeriodosEventos(periodoAvaliacaoId, eventoIndicacaoDestaque.getId(), 0, programasIdsList, null));

			res.addAll(acompanhamentoDao.findDestaquesProducaoByPeriodosEventos(periodoAvaliacaoId, eventoIndicacaoDestaque.getId(), 0, programasIdsList, null));

			for(AcompanhamentoIndicacaoDestaquesDto dto : res) {

				List<String> content = new ArrayList<>();
				content.add(dto.getNomeTipoEvento());
				content.add(dto.getNomeEvento());
				content.add(dto.getNomeAreaAvaliacao());
				content.add(dto.getNomeEgressoOuProducao());
				content.add(dto.getNomeIes() + " (" + dto.getSiglaIes() + ")");
				content.add(dto.getCodigoPPG());
				content.add(dto.getNomePPG());
				content.add(dto.getNivel() + "-" + dto.getModalidade());
				if (eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE) content.add(dto.getNomeDocente());
				content.add(dto.getNomeOutrosEventos() != null ? "Sim" : "Não");
				content.add(dto.getNomeOutrosEventos());
				if (dto.getDtProducao() == null) {
					content.add("-");
				} else {
					Date data = new Date(((java.sql.Timestamp) dto.getDtProducao()).getTime());
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
					content.add(sdf.format(data));
				}
				linhas.add(content.toArray(new String[]{}));
			}

			linhasComAbas.put(montarNomeCelulaBytipoEvento(eventoIndicacaoDestaque), linhas);
			head = new ArrayList<String>();
		}

		List<String> abas = new ArrayList<>(linhasComAbas.keySet());
		Collections.sort(abas);
		Map<String, Collection<String[]>> linhasComAbasOrdenadas = new LinkedHashMap<>();
		for (String aba : abas) {
			linhasComAbasOrdenadas.put(aba, linhasComAbas.get(aba));
		}

		xls = XlsUtil.gerarXLSFileMultiAbas(linhasComAbasOrdenadas);

		if(linhasComAbas.isEmpty())
			throw new NegocioException(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return new AsyncResult<SucupiraTempFile>(xls);
	}

	public String montarNomeCelulaBytipoEvento(EventoIndicacaoDestaque eventoIndicacaoDestaque) {
		String nomeCelula = "";
		String[] primeiroEUltimoAno = getPrimeiroEUltimoAno(eventoIndicacaoDestaque.getAnosString());
		
		if(eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
			nomeCelula = "Egressos - "+primeiroEUltimoAno[0]+" a "+primeiroEUltimoAno[1];
			return  nomeCelula;
		}
		if(eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE) {
			nomeCelula = "Docentes - "+primeiroEUltimoAno[0]+" a "+primeiroEUltimoAno[1];
			return  nomeCelula;
		}
		if(eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO) {
			nomeCelula = "Ciclo Avaliativo - "+primeiroEUltimoAno[0]+" a "+primeiroEUltimoAno[1];
			return  nomeCelula;
		}

		if(eventoIndicacaoDestaque.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO) {
			for (EventoIndicacaoSubtipo subTipoEvento : eventoIndicacaoDestaque.getSubtipos()) {
				if (subTipoEvento.getTipoProducao().isTrabalhoConclusao()) {
					nomeCelula = "TCC_Prod_TCC - " + primeiroEUltimoAno[0] + " a " + primeiroEUltimoAno[1];
				} else {
					if(subTipoEvento.getSubtipoProducao().getId() == SubtipoProducao.ARTIGO_EM_PERIODICO || subTipoEvento.getSubtipoProducao().getId() == SubtipoProducao.ARTIGO_JORNAL_REVISTA) {
						nomeCelula = "TCC_Prod_Artigo-"+primeiroEUltimoAno[0]+" a "+primeiroEUltimoAno[1];
					} else {
						nomeCelula = "TCC_Prod_OutraProd-"+primeiroEUltimoAno[0]+" a "+primeiroEUltimoAno[1];
					}
				}
			}
			
			return  nomeCelula;
		}

		return "";
		
	}
	
	public static String[] getPrimeiroEUltimoAno(String anos) {
        // Divide a string pelos separadores de vírgula
        String[] anosArray = anos.split(",");
        
        // Verifica se há pelo menos dois elementos na array
        if (anosArray.length > 0) {
            String primeiroAno = anosArray[0]; // Primeiro ano
            String ultimoAno = anosArray[anosArray.length - 1]; // Último ano
            
            return new String[]{primeiroAno, ultimoAno};
        } else {
            throw new IllegalArgumentException("A string de entrada não contém anos válidos.");
        }
    }

}
