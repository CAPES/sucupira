<?xml version="1.0" encoding="UTF-8"?> 
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
  "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
  
<html lang="en" xmlns="http://www.w3.org/1999/xhtml"
	xmlns:ui="http://java.sun.com/jsf/facelets"
	xmlns:h="http://java.sun.com/jsf/html"
	xmlns:f="http://java.sun.com/jsf/core"
	xmlns:a4j="http://richfaces.org/a4j"
	xmlns:rich="http://richfaces.org/rich"
	xmlns:c="http://java.sun.com/jsp/jstl/core"
	xmlns:t="http://myfaces.apache.org/tomahawk"
	xmlns:sucupira="http://java.sun.com/jsf/composite/sucupira">
<head>
	
	<title>Plataforma Sucupira</title>

	<meta name="author" content="SuperintendÃªncia de InformÃ¡tica"></meta>
	<meta http-equiv="Content-Type" content="text/html;charset=UTF-8" />
	<meta http-equiv="X-UA-Compatible" content="IE=edge" />
	<link rel="shortcut icon" href="<%= request.getContextPath() %>/images/favicon.ico" type="image/x-icon" />

	
	<link media="all" href="<%= request.getContextPath() %>/css/tema.css" rel="stylesheet" type="text/css">
	<link media="all" href="<%= request.getContextPath() %>/css/sucupira.css" rel="stylesheet" type="text/css">
	<link media="all" href="<%= request.getContextPath() %>/css/jquery-ui.css" rel="stylesheet" type="text/css">
	<link media="all" href="<%= request.getContextPath() %>/css/table-sorter.css" rel="stylesheet" type="text/css">

</head>
<body>
		<div id="barra-brasil">
			<div class="barra">
				<ul>
					<li><a href="http://www.acessoainformacao.gov.br" class="ai" title="Acesso ï¿½ informaï¿½ï¿½o">www.sic.gov.br</a></li>
					<li><a href="http://www.brasil.gov.br" class="brasilgov" title="Portal de Estado do Brasil">www.brasil.gov.br</a></li>
				</ul>
			</div>
		</div>
		<div id="todo">
			<div id="cabecalho" class="container_16">
				<div class="cabecalho-topo">
					<div class="logo grid_8">
						<a href="#" class="sucupira">Plataforma Sucupira</a>
					</div>
					<div class="info-usuario grid_8">
						
					</div>
				</div>
				<div class="cabecalho-rodape clearfix">
					<ui:insert name="cabecalho_rodape">
					</ui:insert>
				</div>
			</div>
		</div>
		
		<div id="conteudo_base">
			<div class="container_16">
				<div class="grid_14 painel margem-rodape">
					<div class="conteudo-painel erros">
						<div class="titulo">Comportamento Inesperado</div>
						
						<img src="<%= request.getContextPath() %>/images/img-ops.png" alt="Erro" class="area-imagem" />
						
						<h5>Caro UsuÃ¡rio</h5>
						<p>
							O sistema comportou-se de maneira inesperada e por isso  nÃ£o foi possÃ­vel realizar com sucesso a operaÃ§Ã£o selecionada.<br/>
							O Setor responsÃ¡vel jÃ¡ foi notificado sobre este problema atravÃ©s de um e-mail automÃ¡tico e providenciarÃ¡ em breve sua correÃ§Ã£o.<br/>
							Pedimos desculpas por eventuais transtornos...
						</p>
						
						<%if((Boolean)request.getAttribute("ambiente")){ %>
							<a href="#" onclick="abrirdiv()">
								<div  title="Exibir StackTrace">
									<h4>Exibir StackTrace</h4>
								</div>
							</a>
							<div id="trace" style="display:none;">
								${trace}
								
							</div>
							<script type="text/javascript">
								function abrirdiv(){
									elemento = document.getElementById('trace');
									
									if(elemento.style.display == 'none'){
										elemento.style.display = 'block'
									}
									else{
										elemento.style.display = 'none'
									}
								}
							</script>
						<%} %>
						
						
						<br/><br/>
						<a href="#" class="icone voltar" onclick="javascript:history.back(-1)">Voltar</a>
					</div>
				</div>
				<div class="grid_1">
					&nbsp;
				</div>
	
			</div>
		</div>
		
		<div id="rodape" >
			
			<div class="container_16">
				<div class="grid_10 esquerda">
						
						<span class="footer-note">
							Setor BancÃ¡rio Norte, Quadra 2, Bloco L, Lote 06, CEP 70040-020 - BrasÃ­lia, DF<br/>
							CNPJ 00889834/0001-08 - Copyright 2010 Capes. Todos os direitos reservados.
						</span>
					</div>
	
					<div class="grid_6 direita">
						<div class="info_sistema">
							<div class="versao_sistema">
								v 1.0.2
							</div>
							<ul class="navegadores">
								<li class="msie inativo" title="Internet Explorer 7 ou superior"><a href="http://windows.microsoft.com/pt-BR/internet-explorer/downloads/ie" target="_blank">Internet Explorer</a></li>
								<li class="mff" title="Mozilla Firefox 1.6 ou superior"><a href="http://br.mozdev.org/firefox/download/" target="_blank">Mozilla Firefox</a></li>
								<li class="gc "><a href="http://www.google.com/intl/pt-BR/chrome/" target="_blank">Chrome</a></li>
								<li class="asf "><a href="http://www.apple.com/safari/download/" target="_blank">Safari</a></li>
							</ul>
						</div>
						<div class="info_equipe">
							<a id="sobre">Sobre a Plataforma</a>
							<div id="dialog_sobre" title="Sobre a Plataforma">
								<p>
									Em 30/05/2012 foi assinado o termo de cooperaÃ§Ã£o entre a CAPES e UFRN para o desenvolvimento de um sistema voltado 
									a coletar informaÃ§Ãµes dos programas de pÃ³s-graduaÃ§Ã£o (PPGs) em tempo real e estabelecer os procedimentos de avaliaÃ§Ã£o com transparÃªncia 
									para toda a comunidade acadÃªmica. Onde esta nova plataforma Ã© chamada de Sucupira.
								</p>
								<p>
									A escolha do nome Ã© uma homenagem ao professor Newton Sucupira, autor do Parecer nÂº 977 de 1965. 
									O documento conceituou e institucionalizou a pÃ³s-graduaÃ§Ã£o brasileira nos moldes como ela Ã© ainda na atualidade.
								</p>
							</div>
						</div>
					</div>
			</div>
			
			
		</div>
	
</body>
</html>
	
