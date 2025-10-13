package br.gov.capes.sucupira.gestaoppg.helper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.ListIterator;

import javax.inject.Inject;
import javax.inject.Named;

import com.google.common.collect.Lists;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.parametrizacao.Parametro;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.scpb.webservice.BolsaCnpq;
import br.gov.capes.scpb.webservice.BolsaDeclaratoria;
import br.gov.capes.scpb.webservice.BolsaExteriorLegado;
import br.gov.capes.scpb.webservice.BolsaSac;
import br.gov.capes.scpb.webservice.BolsaSacLegado;
import br.gov.capes.scpb.webservice.BolsaSacProjeto;
import br.gov.capes.scpb.webservice.BolsaScba;
import br.gov.capes.scpb.webservice.BolsaSgbCapes;
import br.gov.capes.scpb.webservice.BolsaSgbFnde;
import br.gov.capes.scpb.webservice.DadosBolsa;
import br.gov.capes.scpb.webservice.DadosPagamento;
import br.gov.capes.scpb.webservice.ListaDeDadosDeBolsa;
import br.gov.capes.scpb.webservice.PagamentoCnpq;
import br.gov.capes.scpb.webservice.PagamentoSac;
import br.gov.capes.scpb.webservice.PagamentoSacExterior;
import br.gov.capes.scpb.webservice.PagamentoSacLegado;
import br.gov.capes.scpb.webservice.PagamentoScba;
import br.gov.capes.scpb.webservice.PagamentoSgb;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteBolsaDeclaratoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteBolsaDeclaratoria;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaDeclaratoriaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbCapesDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbFndeDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoSgbDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.PagamentoSgbFndeDTO;
import br.gov.capes.sucupira.webservice.scpb.ScpbBolsaService;

@Named
public class BolsaServiceHelper extends AbstractSucupiraHelper {
	
	private static final String ID_MSG_BOLSA = "form:msgBolsa";
	
	private static final String MSG_PADRAO_ERRO_BOLSA = "Erro ao recuperar dados de bolsa.";
	
	private static final String MSG_ERRO_SERVICO_BOLSA = "Erro ao consumir o serviço de bolsas.";
	
	@Inject
	BolsaSacDTO bolsaSacDTO;

	@Inject
	ScpbBolsaService service;

    @Inject
    private ParametroDao parametroDao;


    private int getParametroInt(String codigo) {
        Parametro param = parametroDao.findByCodigo(codigo);
        if (param != null) {

            String parametro = param.getValor();

            if (parametro == null)
                throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");

            try {
                return Integer.parseInt(parametro.trim());
            } catch(NumberFormatException e) {
                throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser numérico, mas o seu valor está \"" + param + "\".");
            }
        } else {
            throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
        }
    }

    private ScpbBolsaService getService(){
		return service;
	}

	public DadosBolsa getHistoricoBolsasByIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		try {
			return getService().getBolsasByIdentificadorRegistrado(dsIdentificadorRegistrado);
		} catch (Exception e) {
			ListaMensagemUtil.addMensagemErro(ID_MSG_BOLSA,MSG_PADRAO_ERRO_BOLSA);
			e.printStackTrace();
			return new DadosBolsa();
		}
	}
	
	public ListaDeDadosDeBolsa getHistoricoBolsasByListaIdentificadorRegistrado(List<DadosBolsaDTO> listaBolsas) {
		try {
			List<String> identificadores = new ArrayList<>();
			for (DadosBolsaDTO dadosBolsa : listaBolsas)
				identificadores.add(dadosBolsa.getIdentificadorRegistrado());

			return getService().getBolsasByIdentificadorRegistrado(identificadores);
		} catch (Exception e) {
			ListaMensagemUtil.addMensagemErro(ID_MSG_BOLSA,MSG_PADRAO_ERRO_BOLSA);
			e.printStackTrace();
			return new ListaDeDadosDeBolsa();
		}
	}
	
	public DadosPagamento getHistoricoPagamentoByIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		try {
			return getService().getHistoricoPagamentosByIdentificadorRegistrado(dsIdentificadorRegistrado);
		} catch (Exception e) {
			ListaMensagemUtil.addMensagemErro(ID_MSG_BOLSA,MSG_PADRAO_ERRO_BOLSA);
			e.printStackTrace();
			return new DadosPagamento();
		}
	}
	
	public void recuperaDadosBolsas(DiscenteLegado dl, String dsIdentificadorRegistrado) throws NegocioException {
		DadosBolsa dadosBolsa = getHistoricoBolsasByIdentificadorRegistrado(dsIdentificadorRegistrado);
		
		if (dadosBolsa == null)
			ListaMensagemUtil.addMensagemErro(ID_MSG_BOLSA,MSG_PADRAO_ERRO_BOLSA);
		else {
			// Bolsas CAPES
			if( ! ValidatorUtil.isEmpty(dadosBolsa.getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado()) ) {
	            dl.setBolsasSac(dadosBolsa.getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado());
	        } else {
	            dl.setBolsasSac(new ArrayList<BolsaSac>());
	            if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsaSac())) {
	                dl.setBolsasSac(dadosBolsa.getBolsaSac());
	            }
	            if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacLegado())) {
	                for(BolsaSacLegado b : dadosBolsa.getBolsasSacLegado()) {
	                    dl.getBolsasSac().add(b);
	                }
	            }
	            if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsaSacProjeto())) {
	                for(BolsaSacProjeto b : dadosBolsa.getBolsaSacProjeto()) {
	                    dl.getBolsasSac().add(b);
	                }
	            }
	        }
	
			dl.setBolsasSacLegado(dadosBolsa.getBolsasSacLegado());
			dl.setBolsasExteriorLegado(dadosBolsa.getBolsasExteriorLegado());
			dl.setBolsasSgbCapes(dadosBolsa.getBolsasSgbCapes());
			dl.setBolsasScba(dadosBolsa.getBolsasScba());
			
			// Outras Bolsas
			dl.setBolsasSgbFnde(dadosBolsa.getBolsasSgbFnde());
			dl.setBolsasCnpq(dadosBolsa.getBolsasCnpq());
			
			// Bolsas Declaratorias
			dl.setBolsasDeclaratorias(dadosBolsa.getBolsasDeclaratorias());
		}
	}
	
	public List<DadosBolsaDTO> recuperaDadosBolsasEmLote(List<DadosBolsaDTO> listaDadosBolsa, Integer ano) throws NegocioException, DAOException {
		List<List<DadosBolsaDTO>> subListas = Lists.partition(listaDadosBolsa, getParametroInt(ParametrosGerais.NUMERO_DISCENTES_SERVICO_BOLSA));
		ListIterator<List<DadosBolsaDTO>> it = subListas.listIterator();
		
		List<DadosBolsaDTO> listaDiscentesSemBolsa = new ArrayList<>();
		while (it.hasNext()) {
			List<DadosBolsaDTO> lista = it.next();
			ListaDeDadosDeBolsa listaBolsas = getHistoricoBolsasByListaIdentificadorRegistrado(lista);
			
			for (DadosBolsaDTO bDTO : listaDadosBolsa) {
				if (listaBolsas.getDadosBolsa().contains(bDTO)) {
					DadosBolsa d = listaBolsas.getDadosBolsa().get(listaBolsas.getDadosBolsa().indexOf(bDTO));

					bDTO.setBolsasSacDTO(populaDadosBolsaSac(d.getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado(), ano));
					bDTO.setBolsasSacLegadoDTO(populaDadosBolsaSacLegado(d.getBolsasSacLegado(), ano));
					bDTO.setBolsasExteriorLegadoDTO(populaDadosBolsaExteriorLegado(d.getBolsasExteriorLegado(), ano));
					bDTO.setBolsasSgbCapesDTO(populaDadosBolsaSgb(d.getBolsasSgbCapes(), ano));
					bDTO.setBolsasScbaDTO(populaDadosBolsaScba(d.getBolsasScba(), ano));

					bDTO.setBolsasSgbFndeDTO(populaDadosBolsaSgbFnde(d.getBolsasSgbFnde(), ano));
					bDTO.setBolsasCnpqDTO(populaDadosBolsaCnpq(d.getBolsasCnpq(), ano));

					bDTO.setBolsasDeclaratoriaDTO(populaDadosBolsaDeclaratoria(d.getBolsasDeclaratorias(), ano));
				}
			}
		}

        for (DadosBolsaDTO bDTO : listaDadosBolsa) {
            if (ValidatorUtil.isEmpty(bDTO.getBolsasSacDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSacLegadoDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasExteriorLegadoDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSgbCapesDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasScbaDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSgbFndeDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasCnpqDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasDeclaratoriaDTO())            )
                listaDiscentesSemBolsa.add(bDTO);
        }

		listaDadosBolsa.removeAll(listaDiscentesSemBolsa);

		Collections.sort(listaDadosBolsa);
		
		return listaDadosBolsa;
	}
	
	public List<DadosBolsaDTO> recuperaDadosBolsasEmLote(List<DadosBolsaDTO> listaDadosBolsa, Integer ano, Integer numeroDiscentesServicoBolsa) throws NegocioException, DAOException {
		List<List<DadosBolsaDTO>> subListas = Lists.partition(listaDadosBolsa, numeroDiscentesServicoBolsa);
		ListIterator<List<DadosBolsaDTO>> it = subListas.listIterator();
		
		List<DadosBolsaDTO> listaDiscentesSemBolsa = new ArrayList<>();
		while (it.hasNext()) {
			List<DadosBolsaDTO> lista = it.next();
			ListaDeDadosDeBolsa listaBolsas = getHistoricoBolsasByListaIdentificadorRegistrado(lista);
			
			for (DadosBolsaDTO bDTO : listaDadosBolsa) {
				if (listaBolsas.getDadosBolsa().contains(bDTO)) {
					DadosBolsa d = listaBolsas.getDadosBolsa().get(listaBolsas.getDadosBolsa().indexOf(bDTO));

					bDTO.setBolsasSacDTO(populaDadosBolsaSac(d.getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado(), ano));
					bDTO.setBolsasSacLegadoDTO(populaDadosBolsaSacLegado(d.getBolsasSacLegado(), ano));
					bDTO.setBolsasExteriorLegadoDTO(populaDadosBolsaExteriorLegado(d.getBolsasExteriorLegado(), ano));
					bDTO.setBolsasSgbCapesDTO(populaDadosBolsaSgb(d.getBolsasSgbCapes(), ano));
					bDTO.setBolsasScbaDTO(populaDadosBolsaScba(d.getBolsasScba(), ano));

					bDTO.setBolsasSgbFndeDTO(populaDadosBolsaSgbFnde(d.getBolsasSgbFnde(), ano));
					bDTO.setBolsasCnpqDTO(populaDadosBolsaCnpq(d.getBolsasCnpq(), ano));

					bDTO.setBolsasDeclaratoriaDTO(populaDadosBolsaDeclaratoria(d.getBolsasDeclaratorias(), ano));
				}
			}
		}

        for (DadosBolsaDTO bDTO : listaDadosBolsa) {
            if (ValidatorUtil.isEmpty(bDTO.getBolsasSacDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSacLegadoDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasExteriorLegadoDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSgbCapesDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasScbaDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasSgbFndeDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasCnpqDTO()) &&
                    ValidatorUtil.isEmpty(bDTO.getBolsasDeclaratoriaDTO())            )
                listaDiscentesSemBolsa.add(bDTO);
        }

		listaDadosBolsa.removeAll(listaDiscentesSemBolsa);

		Collections.sort(listaDadosBolsa);
		
		return listaDadosBolsa;
	}

	public void recuperaDadosPagamentos(DiscenteLegado dl, String dsIdentificadorRegistrado) throws NegocioException {
		DadosPagamento dadosPagamento = getHistoricoPagamentoByIdentificadorRegistrado(dsIdentificadorRegistrado);
		
		if (dadosPagamento == null)
			ListaMensagemUtil.addMensagemErro(ID_MSG_BOLSA,MSG_PADRAO_ERRO_BOLSA);
		else {
			// Pagamentos CAPES
			dl.setPagamentosSac(dadosPagamento.getPagamentosSac());
			dl.setPagamentosSacLegado(dadosPagamento.getPagamentosSacLegado());
			dl.setPagamentosSacExterior(dadosPagamento.getPagamentosSacExterior());
			dl.setPagamentosSgbCapes(dadosPagamento.getPagamentosSgbCapes());
			dl.setPagamentosScba(dadosPagamento.getPagamentosScba());
			
			// Pagamentos Outras Bolsas
			dl.setPagamentosSgbFnde(dadosPagamento.getPagamentosSgbFnde());
			dl.setPagamentosCnpq(dadosPagamento.getPagamentosCnpq());
		}
	}
	
	public DadosBolsaDTO populaDadosBolsaPagamentos(DiscenteLegado discenteLegado, String dsIdentificadorRegistrado, long idDiscente) throws NegocioException {
		recuperaDadosBolsas(discenteLegado, dsIdentificadorRegistrado);
		recuperaDadosPagamentos(discenteLegado, dsIdentificadorRegistrado);
		recuperaDadosBolsaDeclaratoria(discenteLegado, idDiscente);
		
		DadosBolsaDTO dadosBolsa = new DadosBolsaDTO();
		
		if (discenteLegado.getBolsasSac() != null) {
			dadosBolsa.setBolsasSacDTO(populaDadosBolsaSac(discenteLegado.getBolsasSac(), null));
			populaDadosPagamentoSac(discenteLegado, dadosBolsa.getBolsasSacDTO());
		}
		if (discenteLegado.getBolsasSacLegado() != null) {
			dadosBolsa.setBolsasSacLegadoDTO(populaDadosBolsaSacLegado(discenteLegado.getBolsasSacLegado(), null));
			populaDadosPagamentoSacLegado(discenteLegado, dadosBolsa.getBolsasSacLegadoDTO());
		}
		if (discenteLegado.getBolsasExteriorLegado() != null) {
			dadosBolsa.setBolsasExteriorLegadoDTO(populaDadosBolsaExteriorLegado(discenteLegado.getBolsasExteriorLegado(), null));
			populaDadosPagamentoExteriorLegado(discenteLegado, dadosBolsa.getBolsasExteriorLegadoDTO());
		}
		if (discenteLegado.getBolsasSgbCapes() != null) {
			dadosBolsa.setBolsasSgbCapesDTO(populaDadosBolsaSgb(discenteLegado.getBolsasSgbCapes(), null));
			populaDadosPagamentoSgb(discenteLegado, dadosBolsa.getBolsasSgbCapesDTO());
		}
		if (discenteLegado.getBolsasScba() != null) {
			dadosBolsa.setBolsasScbaDTO(populaDadosBolsaScba(discenteLegado.getBolsasScba(), null));
			populaDadosPagamentoScba(discenteLegado, dadosBolsa.getBolsasScbaDTO());
		}
		if (discenteLegado.getBolsasSgbFnde() != null) {
			dadosBolsa.setBolsasSgbFndeDTO(populaDadosBolsaSgbFnde(discenteLegado.getBolsasSgbFnde(), null));
			populaDadosPagamentoSgbFnde(discenteLegado, dadosBolsa.getBolsasSgbFndeDTO());
		}
		if (discenteLegado.getBolsasCnpq() != null) {
			dadosBolsa.setBolsasCnpqDTO(populaDadosBolsaCnpq(discenteLegado.getBolsasCnpq(), null));
			populaDadosPagamentoCnpq(discenteLegado, dadosBolsa.getBolsasCnpqDTO());
		}
		if (discenteLegado.getBolsasDeclaratorias() != null)
			dadosBolsa.setBolsasDeclaratoriaDTO(populaDadosBolsaDeclaratoria(discenteLegado.getBolsasDeclaratorias(), null));
		
		
		return dadosBolsa;
	}
	
	private void recuperaDadosBolsaDeclaratoria(DiscenteLegado discenteLegado, long idDiscente) {
		
		List<DiscenteBolsaDeclaratoria> discenteBolsas = getDao(DiscenteBolsaDeclaratoriaDao.class).findBolsasByDiscenteToView(idDiscente);
		if(discenteBolsas.isEmpty())
			return;
		
		List<BolsaDeclaratoria> bolsas = new ArrayList<>();
		for(DiscenteBolsaDeclaratoria b : discenteBolsas) {
			
			BolsaDeclaratoria bd = new BolsaDeclaratoria();
			bd.setIdDiscente(b.getDiscente().getId());
			bd.setIdBolsa(b.getId());
			bd.setSiglaIESEstudo(b.getDiscente().getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getSgInstituicaoEnsino());
			bd.setModalidadeBolsa(b.getDiscente().getGrauAcademico().getNome());
			bd.setSituacao(b.getDescricaoSituacao());
			bd.setDataSituacao(CalendarUtil.convertToXMLGregorianCalendar(b.getDtSituacaoBolsa()));
			bd.setInicioBolsa(CalendarUtil.convertToXMLGregorianCalendar(b.getDtInicioBolsa()));
			bd.setFimBolsa(CalendarUtil.convertToXMLGregorianCalendar(b.getDtFimBolsa()));
			bd.setIdAgenciaFomento(b.getProgramaFinanciador().getId());
			bd.setNomeAgenciaFomento(b.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa());
			bd.setDocumentoAgenciaFomento(b.getProgramaFinanciador().getFinanciador().getPessoa().getDsIdentificadorRegistrado());
			bd.setTipoDocumentoAgenciaFomento(b.getProgramaFinanciador().getFinanciador().getPessoa().getTipoIdentificador().getDescricao());
			
			bolsas.add(bd);
		}
		
		discenteLegado.setBolsasDeclaratorias(bolsas);
		
	}

	public List<BolsaSacDTO> populaDadosBolsaSac(List<BolsaSac> bolsas, Integer filtroAno) {
		List<BolsaSacDTO> listaBolsas = new ArrayList<BolsaSacDTO>();

		for (BolsaSac bolsa : bolsas) {
		    if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getInicioBolsa().toGregorianCalendar().getTime(), bolsa.getFimBolsa().toGregorianCalendar().getTime()))
		        continue;
            else {
                BolsaSacDTO b = new BolsaSacDTO();

                if(ValidatorUtil.isNotEmpty(bolsa.getIdBolsa())) {
                    b.setIdBolsa(bolsa.getIdBolsa());
                }
                b.setIdDiscente(bolsa.getIdDiscente());
                b.setNomeBolsa(bolsa.getNomeProgramaCapes());
                b.setSiglaBolsa(bolsa.getSiglaProgramaCapes());
                b.setSiglaIes(bolsa.getSiglaIESEstudo());
                b.setModalidadeBolsa(bolsa.getModalidadeBolsa());
                b.setSituacaoBolsa(bolsa.getDescricaoSituacao());
                b.setDataSituacao(bolsa.getDataSituacao());
                b.setInicioBolsa(bolsa.getInicioBolsa());
                b.setFimBolsa(bolsa.getFimBolsa());

                b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());


                b.setListaPagamentos(new ArrayList<PagamentoSacDTO>());

                listaBolsas.add(b);
            }
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoSac(DiscenteLegado discenteLegado, List<BolsaSacDTO> listaBolsas) {
		for (BolsaSacDTO bolsaDTO : listaBolsas) {
			for (PagamentoSac pagamento : discenteLegado.getPagamentosSac()) {
				if (pagamento.getIdBolsa() == bolsaDTO.getIdBolsa()) {
					PagamentoSacDTO p = new PagamentoSacDTO();
					
					p.setIdPagamento(pagamento.getIdHistoricoPagamento());
					p.setIdBolsa(pagamento.getIdBolsa());
					p.setMoeda(pagamento.getSimboloMoeda());
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataPagamento(pagamento.getDataPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					p.setTipoPagamento(pagamento.getTipoPagamento());
					p.setTipoLancamento(pagamento.getTipoLancamento());

					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaSacLegadoDTO> populaDadosBolsaSacLegado(List<BolsaSacLegado> bolsas, Integer filtroAno) {
		List<BolsaSacLegadoDTO> listaBolsaSacLegado = new ArrayList<BolsaSacLegadoDTO>();
		
		for (BolsaSacLegado bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getInicioBolsa().toGregorianCalendar().getTime(), bolsa.getFimBolsa().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaSacLegadoDTO b = new BolsaSacLegadoDTO();

				b.setIdDiscente(bolsa.getIdDiscente());
				b.setNomeBolsa(bolsa.getNomeProgramaCapes());
				b.setSiglaBolsa(bolsa.getProgramaCapes());
				b.setSiglaIes(bolsa.getSiglaIESEstudo());
				b.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				b.setSituacaoBolsa(bolsa.getDescricaoSituacao());
				b.setDataSituacao(bolsa.getDataSituacao());
				b.setInicioBolsa(bolsa.getInicioBolsa());
				b.setFimBolsa(bolsa.getFimBolsa());
				b.setListaPagamentos(new ArrayList<PagamentoSacLegadoDTO>());

                b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());


				listaBolsaSacLegado.add(b);
			}
		}
		
		return listaBolsaSacLegado;
	}

	private void populaDadosPagamentoSacLegado(DiscenteLegado discenteLegado, List<BolsaSacLegadoDTO> listaBolsaSacLegado) {
		for (BolsaSacLegadoDTO bolsaDTO : listaBolsaSacLegado) {
			for (PagamentoSacLegado pagamento : discenteLegado.getPagamentosSacLegado()) {
				
				// Verifica se a data de referência do pagamento está contido no período da bolsa.
				if (bolsaDTO.getInicioBolsa().toGregorianCalendar().compareTo(pagamento.getDataReferencia().toGregorianCalendar()) 
						* pagamento.getDataReferencia().toGregorianCalendar().compareTo(bolsaDTO.getFimBolsa().toGregorianCalendar()) >= 0) {
					
					PagamentoSacLegadoDTO p = new PagamentoSacLegadoDTO();
					
					p.setMoeda(pagamento.getMoeda());
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					p.setTipoPagamento(pagamento.getTipoPagamento());
					p.setTipoLancamento(pagamento.getTipoLancamento());
					
					listaBolsaSacLegado.get(listaBolsaSacLegado.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaExteriorLegadoDTO> populaDadosBolsaExteriorLegado(List<BolsaExteriorLegado> bolsas, Integer filtroAno) {
		List<BolsaExteriorLegadoDTO> listaBolsas = new ArrayList<BolsaExteriorLegadoDTO>();
		
		for (BolsaExteriorLegado bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getInicioBolsa().toGregorianCalendar().getTime(), bolsa.getFimBolsa().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaExteriorLegadoDTO b = new BolsaExteriorLegadoDTO();

				b.setIdDiscente(bolsa.getIdDiscente());
				b.setIdBolsa(Long.parseLong(bolsa.getProcesso().trim()));
				b.setNomeBolsa(bolsa.getNomeProgramaCapes());
				b.setSiglaBolsa(bolsa.getProgramaCapes());
				b.setSiglaIes(bolsa.getSiglaIESEstudo());
				b.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				b.setSituacaoBolsa(bolsa.getDescricaoSituacao());
				b.setDataSituacao(bolsa.getDataSituacao());
				b.setInicioBolsa(bolsa.getInicioBolsa());
				b.setFimBolsa(bolsa.getFimBolsa());
				b.setListaPagamentos(new ArrayList<PagamentoExteriorLegadoDTO>());

				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoExteriorLegado(DiscenteLegado discenteLegado, List<BolsaExteriorLegadoDTO> listaBolsas) {
		for (BolsaExteriorLegadoDTO bolsaDTO : listaBolsas) {
			for (PagamentoSacExterior pagamento : discenteLegado.getPagamentosSacExterior()) {
				if (Long.parseLong(pagamento.getIdProcesso().trim()) == bolsaDTO.getIdBolsa()) {
					PagamentoExteriorLegadoDTO p = new PagamentoExteriorLegadoDTO();
					
					p.setIdBolsa(Long.parseLong(pagamento.getIdProcesso().trim()));
					p.setMoeda(pagamento.getMoeda());
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataPagamento(pagamento.getDataPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					p.setTipoPagamento(pagamento.getTipoPagamento());
					
					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaSgbCapesDTO> populaDadosBolsaSgb(List<BolsaSgbCapes> bolsas, Integer filtroAno) {
		List<BolsaSgbCapesDTO> listaBolsas = new ArrayList<BolsaSgbCapesDTO>();
		
		for (BolsaSgbCapes bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getDataInicioVigencia().toGregorianCalendar().getTime(), bolsa.getDataFimVigencia().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaSgbCapesDTO b = new BolsaSgbCapesDTO();

				b.setIdBolsa(bolsa.getVinculacaoBolsista());
				b.setNomeBolsa(bolsa.getNomeProgramaCapes());
				b.setSiglaBolsa(bolsa.getProgramaCapes());
				b.setSiglaIes(ValidatorUtil.isNotEmpty(bolsa.getSiglaIESEstudo()) ? bolsa.getSiglaIESEstudo() : bolsa.getNomeIESEstudo());
				b.setModalidadeBolsa(bolsa.getModalidade());
				b.setSituacaoBolsa(bolsa.getDescricaoSituacao());
				b.setInicioBolsa(bolsa.getDataInicioVigencia());
				b.setFimBolsa(bolsa.getDataFimVigencia());
				b.setListaPagamentos(new ArrayList<PagamentoSgbDTO>());

                b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());



				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoSgb(DiscenteLegado discenteLegado, List<BolsaSgbCapesDTO> listaBolsas) {
		for (BolsaSgbCapesDTO bolsaDTO : listaBolsas) {
			for (PagamentoSgb pagamento : discenteLegado.getPagamentosSgbCapes()) {
				if (pagamento.getCoVinculacao() == bolsaDTO.getIdBolsa()) {
					PagamentoSgbDTO p = new PagamentoSgbDTO();
					
					p.setIdBolsa(pagamento.getCoVinculacao());
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataPagamento(pagamento.getDataPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					
					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaScbaDTO> populaDadosBolsaScba(List<BolsaScba> bolsas, Integer filtroAno) {
		List<BolsaScbaDTO> listaBolsas = new ArrayList<BolsaScbaDTO>();
		
		for (BolsaScba bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getInicioBolsa().toGregorianCalendar().getTime(), bolsa.getTerminoBolsa().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaScbaDTO b = new BolsaScbaDTO();

				b.setIdDiscente(bolsa.getIdDiscente());
				b.setIdBolsa(bolsa.getNumeroProcesso());
				b.setNomeBolsa(bolsa.getNomeProgramaCapes());
				b.setSiglaBolsa(bolsa.getProgramaCapes());
				b.setSiglaIes(bolsa.getIesEstudo());
				b.setModalidadeBolsa(bolsa.getModalidade());
				b.setSituacaoBolsa(bolsa.getSituacao());
				b.setInicioBolsa(bolsa.getInicioBolsa());
				b.setFimBolsa(bolsa.getTerminoBolsa());
				b.setListaPagamentos(new ArrayList<PagamentoScbaDTO>());

                b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());

				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoScba(DiscenteLegado discenteLegado, List<BolsaScbaDTO> listaBolsas) {
		for (BolsaScbaDTO bolsaDTO : listaBolsas) {
			for (PagamentoScba pagamento : discenteLegado.getPagamentosScba()) {
				if (pagamento.getNumeroProcesso().equals(bolsaDTO.getIdBolsa())) {
					PagamentoScbaDTO p = new PagamentoScbaDTO();
					
					p.setIdBolsa(pagamento.getNumeroProcesso());
					p.setMoeda(pagamento.getSimboloMoeda());
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataPagamento(pagamento.getDataPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					p.setTipoPagamento(pagamento.getRubrica());
					p.setTipoLancamento(pagamento.getSituacao());
					
					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaDeclaratoriaDTO> populaDadosBolsaDeclaratoria(List<BolsaDeclaratoria> bolsas, Integer filtroAno) {
		List<BolsaDeclaratoriaDTO> listaBolsas = new ArrayList<BolsaDeclaratoriaDTO>();
		
		for (BolsaDeclaratoria bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getInicioBolsa().toGregorianCalendar().getTime(), bolsa.getFimBolsa().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaDeclaratoriaDTO b = new BolsaDeclaratoriaDTO();
				
				b.setIdDiscente(bolsa.getIdDiscente());
				b.setIdBolsa(bolsa.getIdBolsa());
				b.setSiglaIes(bolsa.getSiglaIESEstudo());
				b.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				b.setSituacaoBolsa(bolsa.getSituacao());
				b.setDataSituacao(bolsa.getDataSituacao());
				b.setInicioBolsa(bolsa.getInicioBolsa());
				b.setFimBolsa(bolsa.getFimBolsa());

                b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());

				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}
	
	public List<BolsaSgbFndeDTO> populaDadosBolsaSgbFnde(List<BolsaSgbFnde> bolsas, Integer filtroAno) {
		List<BolsaSgbFndeDTO> listaBolsas = new ArrayList<BolsaSgbFndeDTO>();
		
		for (BolsaSgbFnde bolsa : bolsas) {
			if (ValidatorUtil.isNotEmpty(filtroAno)
					&& (ValidatorUtil.isNotEmpty(bolsa.getDataInicioVigencia()) && ValidatorUtil.isNotEmpty(bolsa.getDataFimVigencia()))
					&& !CalendarUtil.isAnoContindoPeriodo(filtroAno, bolsa.getDataInicioVigencia().toGregorianCalendar().getTime(), bolsa.getDataFimVigencia().toGregorianCalendar().getTime()))
				continue;
			else {
				BolsaSgbFndeDTO b = new BolsaSgbFndeDTO();

				b.setSiglaBolsa(bolsa.getProgramaCapes());
				b.setSiglaIes(ValidatorUtil.isNotEmpty(bolsa.getSiglaIESEstudo()) ? bolsa.getSiglaIESEstudo() : bolsa.getNomeIESEstudo());
				b.setModalidadeBolsa(bolsa.getModalidade());
				b.setSituacaoBolsa(ValidatorUtil.isNotEmpty(bolsa.getDescricaoSituacao()) ? bolsa.getDescricaoSituacao() : "-");
				b.setInicioBolsa(bolsa.getDataInicioVigencia());
				b.setFimBolsa(bolsa.getDataFimVigencia());
				b.setListaPagamentos(new ArrayList<PagamentoSgbFndeDTO>());
				
				b.setIdAgenciaFomento(bolsa.getIdAgenciaFomento());
                b.setNomeAgenciaFomento(bolsa.getNomeAgenciaFomento());
                b.setDocumentoAgenciaFomento(bolsa.getDocumentoAgenciaFomento());
                b.setTipoDocumentoAgenciaFomento(bolsa.getTipoDocumentoAgenciaFomento());

				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoSgbFnde(DiscenteLegado discenteLegado, List<BolsaSgbFndeDTO> listaBolsas) {
		for (BolsaSgbFndeDTO bolsaDTO : listaBolsas) {
			for (PagamentoSgb pagamento : discenteLegado.getPagamentosSgbFnde()) {
				GregorianCalendar gc = new GregorianCalendar();
				gc.set(Integer.parseInt(pagamento.getDataReferencia().substring(0, 4)), Integer.parseInt(pagamento.getDataReferencia().substring(4, 6)), 1);
				
				// Verifica se a data de referência do pagamento está contido no período da bolsa.
				if (bolsaDTO.getInicioBolsa()!=null && bolsaDTO.getFimBolsa()!=null &&  bolsaDTO.getInicioBolsa().toGregorianCalendar().compareTo(gc) * gc.compareTo(bolsaDTO.getFimBolsa().toGregorianCalendar()) >= 0) {
					PagamentoSgbFndeDTO p = new PagamentoSgbFndeDTO();
					
					p.setValor(pagamento.getValor());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					
					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}
	
	public List<BolsaCnpqDTO> populaDadosBolsaCnpq(List<BolsaCnpq> bolsas, Integer filtroAno) {
		List<BolsaCnpqDTO> listaBolsas = new ArrayList<BolsaCnpqDTO>();
		
		for (BolsaCnpq bolsa : bolsas) {

			SimpleDateFormat formatter = new SimpleDateFormat("yyyyMM");

			Date dataInicio = null;
			Date dataFim = null;

			try {
				dataInicio = formatter.parse(bolsa.getInicioBolsa());
				dataFim = formatter.parse(bolsa.getFimBolsa());
			} catch (ParseException e) {
				e.printStackTrace();
			}

			if (ValidatorUtil.isNotEmpty(filtroAno) && !CalendarUtil.isAnoContindoPeriodo(filtroAno, dataInicio, dataFim))
				continue;
			else {
				BolsaCnpqDTO b = new BolsaCnpqDTO();

				b.setModalidadeBolsa(bolsa.getModalidade());
				b.setInicioBolsa(bolsa.getInicioBolsa());
				b.setFimBolsa(bolsa.getFimBolsa());
				b.setListaPagamentos(new ArrayList<PagamentoCnpqDTO>());

				listaBolsas.add(b);
			}
		}
		
		return listaBolsas;
	}

	private void populaDadosPagamentoCnpq(DiscenteLegado discenteLegado, List<BolsaCnpqDTO> listaBolsas) {
		for (BolsaCnpqDTO bolsaDTO : listaBolsas) {
			for (PagamentoCnpq pagamento : discenteLegado.getPagamentosCnpq()) {
				// Verifica se a data de referência do pagamento está contido no período da bolsa.
				if (bolsaDTO.getInicioBolsa().compareTo(pagamento.getDataReferencia()) * pagamento.getDataReferencia().compareTo(bolsaDTO.getFimBolsa()) >= 0) {
					PagamentoCnpqDTO p = new PagamentoCnpqDTO();
					
					p.setIdPagamento(pagamento.getIdentificador());
					p.setStatusPagamento(pagamento.getStatusPagamento());
					p.setDataReferencia(pagamento.getDataReferencia());
					
					listaBolsas.get(listaBolsas.indexOf(bolsaDTO)).getListaPagamentos().add(p);
				}
			}
		}
	}

	public boolean existemBolsasCapes(DadosBolsaDTO dadosBolsa) {
		if (ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacDTO()) || ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacLegadoDTO()) || ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasExteriorLegadoDTO()) ||
				ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbCapesDTO()) || ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasScbaDTO()))
			return true;
		return false;
	}

	public boolean existemBolsasOutrasAgencias(DadosBolsaDTO dadosBolsa) {
		if (ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbFndeDTO()) || ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasCnpqDTO()))
			return true;
		return false;
	}

	public boolean existemBolsasDeclaratorias(DadosBolsaDTO dadosBolsa) {
		if (ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasDeclaratoriaDTO()))
			return true;
		return false;
	}
}