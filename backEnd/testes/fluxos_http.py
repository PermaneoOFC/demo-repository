"""Testes HTTP reais. Executar somente em uma instância de teste local (ver README)."""
import concurrent.futures
import json
import os
import secrets
import sys
import uuid
from pathlib import Path
from urllib import error, request, parse

base = os.environ.get("TEST_API", "http://127.0.0.1:8080").rstrip("/")
if parse.urlparse(base).hostname not in {"localhost", "127.0.0.1", "::1"}:
    raise SystemExit("A suíte cria dados fictícios e exige uma API de teste local.")
saida = Path(os.environ.get("TEST_OUTPUT", "evidencias"))
saida.mkdir(exist_ok=True, parents=True)
casos = []
token = ""
sufixo = uuid.uuid4().hex[:10]
senha = secrets.token_urlsafe(24)
email_admin = os.environ["TEST_ADMIN_EMAIL"]
senha_admin = os.environ["TEST_ADMIN_PASSWORD"]
origem = int(os.environ["TEST_INSTITUTION_ID"])
ids = {}
entradas = {}

def chamar(metodo, rota, corpo=None, esperado=200, credencial=None):
    headers = {"Content-Type": "application/json"}
    chave = token if credencial is None else credencial
    if chave:
        headers["Authorization"] = "Bearer " + chave
    url = base + "/api/" + rota
    req = request.Request(url, data=json.dumps(corpo).encode() if corpo is not None else None, headers=headers, method=metodo)
    try:
        with request.urlopen(req, timeout=30) as resp:
            status, raw = resp.status, resp.read()
    except error.HTTPError as e:
        status, raw = e.code, e.read()
    dados = json.loads(raw) if raw else None
    registro = dict(metodo=metodo, url="/api/"+rota, corpo=corpo, esperado=esperado, obtido=status, resultado="OK" if status==esperado else "FALHOU")
    if isinstance(corpo,dict) and "senha" in corpo:
        registro["corpo"] = dict(corpo,senha="{{senha}}")
    casos.append(registro)
    if status != esperado:
        raise AssertionError((metodo,rota,esperado,status,dados.get("mensagem") if isinstance(dados,dict) else None))
    return dados

def login(email,pw,inst):
    return chamar("POST","auth/login",dict(emailUsuario=email,senha=pw,idInstituicao=inst),credencial="")["token"]

def criar(rota, chave, corpo):
    obj = chamar("POST",rota,corpo,201)
    ids[rota] = obj[chave]
    entradas[rota] = corpo
    return obj[chave]

def fluxo():
    global token
    chamar("GET","status",esperado=401,credencial="")
    chamar("POST","auth/login",dict(emailUsuario=email_admin,senha=senha,idInstituicao=origem),401,credencial="")
    token=login(email_admin,senha_admin,origem)
    origem_token=token
    chamar("GET","status")
    escola=dict(nomeInstituicao="Escola QA "+sufixo,cnpjInstituicao=sufixo,emailInstituicao="qa@example.org",telefoneInstituicao="11900000000")
    inst=criar("instituicoes","idInstituicao",escola)
    token=login(email_admin,senha_admin,inst)
    chamar("GET","instituicoes")
    chamar("GET",f"instituicoes/{inst}")
    chamar("PUT",f"instituicoes/{inst}",escola)
    chamar("GET",f"instituicoes/{origem}",esperado=404)
    perfis={p["nomePerfil"]:p["idPerfil"] for p in chamar("GET","perfis")}
    pessoas={}
    for role in ("ALUNO","PROFESSOR","COORDENADOR","DIRETOR"):
        email=role.lower()+sufixo+"@example.org"
        u=dict(nomeUsuario=role,emailUsuario=email,senha=senha,idInstituicao=inst,idPerfil=perfis[role])
        uid=chamar("POST","usuarios",u,201)["idUsuario"]
        pessoas[role]=(uid,login(email,senha,inst))
    uid,estudante=pessoas["ALUNO"]
    pid,prof=pessoas["PROFESSOR"]
    cid,coord=pessoas["COORDENADOR"]
    did,diretor=pessoas["DIRETOR"]
    chamar("PUT",f"usuarios/{uid}",dict(nomeUsuario="Estudante QA",emailUsuario="aluno"+sufixo+"@example.org"))
    chamar("GET","usuarios")
    chamar("GET",f"usuarios/{uid}")
    chamar("POST","usuarios",u,409)
    chamar("POST","usuarios",dict(u,idInstituicao=origem),403)
    chamar("PATCH",f"usuarios/{did}/ativo",dict(ativo=False),204)
    chamar("GET","status",esperado=401,credencial=diretor)
    chamar("PATCH",f"usuarios/{did}/ativo",dict(ativo=True),204)
    chamar("PATCH",f"usuarios/{did}/perfil",dict(idPerfil=perfis["COORDENADOR"]),204)
    chamar("GET","status",esperado=401,credencial=diretor)
    chamar("POST","usuarios/vinculos",dict(idUsuario=did,idPerfil=perfis["DIRETOR"]),201,credencial=origem_token)
    aluno=criar("alunos","idAluno",dict(nome="Estudante QA",codigoExterno="A1",idUsuario=uid))
    segundo=chamar("POST","alunos",dict(nome="Estudante B"),201)["idAluno"]
    professor=criar("professores","idProfessor",dict(nome="Docente QA",idUsuario=pid))
    turma=criar("turmas","idTurma",dict(nomeTurma="Turma QA",anoLetivo=2026))
    outra=chamar("POST","turmas",dict(nomeTurma="Turma B",anoLetivo=2026),201)["idTurma"]
    disc=criar("disciplinas","idDisciplina",dict(nomeDisciplina="Matemática"))
    mat=criar("matriculas","idMatricula",dict(idAluno=aluno,idTurma=turma,dataMatricula="2026-01-10"))
    mat2=chamar("POST","matriculas",dict(idAluno=segundo,idTurma=turma,dataMatricula="2026-01-10"),201)["idMatricula"]
    mat3=chamar("POST","matriculas",dict(idAluno=segundo,idTurma=outra,dataMatricula="2026-01-10"),201)["idMatricula"]
    atr=criar("atribuicoes","idTurmaProfessor",dict(idProfessor=professor,idTurma=turma,idDisciplina=disc))
    chamar("GET",f"alunos?idTurma={turma}")
    chamar("GET",f"turmas?idProfessor={professor}",credencial=prof)
    chamar("GET",f"disciplinas?idTurma={turma}",credencial=estudante)
    resp=criar("responsaveis","idResponsavel",dict(nome="Familiar QA",email="familiar@example.org"))
    fam=criar("alunos-responsaveis","idAlunoResponsavel",dict(idAluno=aluno,idResponsavel=resp,parentesco="Mãe",recebeNotificacao=True))
    outro=chamar("POST","responsaveis",dict(nome="Segundo familiar"),201)["idResponsavel"]
    chamar("POST","alunos-responsaveis",dict(idAluno=aluno,idResponsavel=outro,recebeNotificacao=False),201)
    cfg=criar("configuracoes-frequencia","idConfiguracao",dict(limitePercentual=25,aulasMinimas=2,considerarJustificadas=False))
    regra=dict(percentualFaltas=20,nivelAlerta="ACOMPANHAR",prioridade="MEDIA",acaoRecomendada="Conversar com o estudante.",notificarAluno=True,notificarResponsavel=True,notificarCoordenacao=True,exigeAvaliacaoInstitucional=True)
    criar("regras-alerta","idRegra",regra)
    ralta=chamar("POST","regras-alerta",dict(regra,percentualFaltas=75,nivelAlerta="REVISAR"),201)["idRegra"]
    aula=criar("aulas","idAula",dict(idTurmaProfessor=atr,dataAula="2026-02-10",numeroAula=1))
    aula2=chamar("POST","aulas",dict(idTurmaProfessor=atr,dataAula="2026-02-11"),201,credencial=prof)["idAula"]
    chamar("POST","frequencias",dict(idAula=aula,idMatricula=mat3,statusFrequencia="FALTA"),400)
    assert chamar("GET","relatorios/frequencia")["percentualFaltas"] is None
    f=dict(idAula=aula,idMatricula=mat,statusFrequencia="FALTA")
    freq=criar("frequencias","idFrequencia",dict(f,registradoPor=uid))
    assert chamar("GET",f"frequencias/{freq}")["registradoPor"]!=uid
    assert not chamar("GET","alertas")
    chamar("POST","frequencias",f,409)
    chamar("POST","frequencias/lote",[dict(f,idAula=aula2,statusFrequencia="PRESENTE"),dict(f,idAula=aula2,idMatricula=mat2)],201,credencial=prof)
    periodo=dict(idAluno=aluno,inicio="2026-01-01",fim="2026-12-31")
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(lambda _:chamar("POST","alertas/reprocessar",periodo,204),range(4)))
    alertas=chamar("GET","alertas")
    assert len(alertas)==1 and alertas[0]["percentualFaltas"]==50
    alerta=ids["alertas"]=alertas[0]["idAlerta"]
    notif=chamar("GET","notificacoes?naoVisualizadas=true",credencial=estudante)
    assert len(notif)==1 and notif[0]["statusEnvio"]=="PENDENTE"
    fila=chamar("GET","notificacoes/fila")
    familiares=[d for d in fila if d["idResponsavel"] is not None]
    assert len(familiares)==1 and familiares[0]["idResponsavel"]==resp
    nid=notif[0]["idAlertaDestinatario"]
    chamar("GET",f"notificacoes/{nid}",credencial=estudante)
    chamar("PATCH",f"notificacoes/{nid}/visualizar",esperado=204,credencial=estudante)
    assert not chamar("GET","notificacoes?naoVisualizadas=true",credencial=estudante)
    chamar("PATCH",f"notificacoes/{nid}/entrega",dict(sucesso=False,mensagemErro="Retorno de falha da fixture"),204)
    chamar("PATCH",f"notificacoes/{nid}/entrega",dict(sucesso=True),204)
    assert chamar("GET","notificacoes",credencial=coord)
    chamar("PUT",f"frequencias/{freq}",dict(f,statusFrequencia="JUSTIFICADA",justificativa="Documento recebido"))
    assert chamar("GET","alertas")[0]["statusAlerta"]=="SUPERADO"
    chamar("PUT",f"frequencias/{freq}",f)
    freq2=chamar("GET",f"frequencias/aula/{aula2}?idMatricula={mat}")[0]["idFrequencia"]
    chamar("PUT",f"frequencias/{freq2}",dict(f,idAula=aula2))
    ativos=chamar("GET","alertas?statusAlerta=PENDENTE")
    assert len(ativos)==1 and ativos[0]["idRegra"]==ralta
    chamar("GET",f"frequencias/matricula/{mat}?idDisciplina={disc}&inicio=2026-01-01&fim=2026-12-31")
    av=criar("avaliacoes","idAvaliacao",dict(idTurmaProfessor=atr,titulo="Projeto",valorMaximo=20,dataAvaliacao="2026-02-12"))
    av2=chamar("POST","avaliacoes",dict(idTurmaProfessor=atr,titulo="Prova",valorMaximo=10),201)["idAvaliacao"]
    nota=dict(idAvaliacao=av,idMatricula=mat,nota=16)
    criar("resultados","idResultado",nota)
    chamar("POST","resultados",nota,409)
    chamar("POST","resultados",dict(nota,idMatricula=mat2,nota=21),400)
    chamar("POST","resultados",dict(nota,idMatricula=mat3),400)
    chamar("POST","resultados",dict(nota,nota=-1),400)
    assert chamar("GET","relatorios/desempenho",credencial=estudante)[0]["media"]==8
    chamar("POST","resultados/lote",[dict(nota,idAvaliacao=av2,nota=8),dict(nota,idAvaliacao=av2,idMatricula=mat2,nota=7)],201,credencial=prof)
    criar("registros-pedagogicos","idRegistro",dict(idAluno=aluno,idProfessor=professor,tipoRegistro="OBSERVACAO",descricao="Solicitou revisão do conteúdo."))
    ac=criar("acompanhamentos","idAcompanhamento",dict(idAluno=aluno,idResponsavel=cid,titulo="Apoio escolar",descricao="Retomar contato.",prioridade="BAIXA",dataInicio="2026-02-12"))
    chamar("PATCH",f"alertas/{alerta}/acompanhamento",dict(idAcompanhamento=ac),204)
    chamar("POST",f"acompanhamentos/{ac}/intervencoes",dict(descricao="Combinada revisão com a turma."),201)
    chamar("PATCH",f"acompanhamentos/{ac}",dict(status="EM_ANDAMENTO",prioridade="ALTA"),204)
    chamar("GET",f"acompanhamentos/aluno/{aluno}?idResponsavel={cid}&prioridade=ALTA")
    chamar("PATCH",f"acompanhamentos/{ac}/encerrar")
    assert len(chamar("GET",f"acompanhamentos/{ac}/intervencoes"))==4
    chamar("PATCH",f"alertas/{ativos[0]['idAlerta']}/resolver",esperado=204)
    integ=criar("integracoes","idIntegracao",dict(nomeSistema="Sistema de teste",tipoIntegracao="IMPORTACAO"))
    sync=criar("sincronizacoes","idSincronizacao",dict(idIntegracao=integ,tipoOperacao="IMPORTACAO"))
    chamar("PATCH",f"sincronizacoes/{sync}/finalizar",dict(quantidadeRegistros=3),204)
    assert chamar("GET",f"sincronizacoes/{sync}")["statusSincronizacao"]=="CONCLUIDA"
    for rota,i in ids.items():
        if rota!="instituicoes":
            chamar("GET",rota+"?page=0&size=2")
            chamar("GET",f"{rota}/{i}")
    for rota in ("alunos","professores","turmas","disciplinas","matriculas","frequencias","resultados","responsaveis","alunos-responsaveis","integracoes","regras-alerta","configuracoes-frequencia"):
        chamar("PUT",f"{rota}/{ids[rota]}",entradas[rota])
    chamar("PUT",f"matriculas/{mat}",dict(entradas["matriculas"],statusMatricula="INATIVA"))
    chamar("POST","frequencias",f,400)
    chamar("PUT",f"matriculas/{mat}",entradas["matriculas"])
    # A segunda entrada inválida deve desfazer a primeira, inclusive nas tabelas de alertas.
    nova=chamar("POST","aulas",dict(idTurmaProfessor=atr,dataAula="2026-03-01"),201)["idAula"]
    chamar("POST","frequencias/lote",[dict(f,idAula=nova),dict(f,idAula=nova,idMatricula=mat3)],400)
    assert not chamar("GET",f"frequencias/aula/{nova}")
    chamar("GET","registros-pedagogicos?tipoRegistro=OBSERVACAO&inicio=2026-01-01")
    assert chamar("GET","dashboard/direcao")["alunos"]==2
    assert chamar("GET","dashboard/professor",credencial=prof)["turmas"]
    assert chamar("GET","portal/estudante",credencial=estudante)["alunos"][0]["idAluno"]==aluno
    assert len(chamar("GET",f"turmas/{turma}/carometro",credencial=prof))==2
    chamar("GET",f"turmas/{outra}/carometro",esperado=404,credencial=prof)
    chamar("GET",f"alunos/{segundo}",esperado=404,credencial=estudante)
    chamar("GET","registros-pedagogicos",esperado=403,credencial=estudante)
    chamar("GET","dashboard/direcao",esperado=403,credencial=prof)
    chamar("GET",f"alunos/{aluno}",esperado=404,credencial=origem_token)
    chamar("POST","matriculas",dict(idAluno=aluno,idTurma=turma,dataMatricula="2026-01-01"),404,credencial=origem_token)
    chamar("POST","alunos",{},400)
    chamar("GET","alunos?size=0",esperado=400)
    chamar("GET","frequencias?inicio=ontem",esperado=400)
    janela=dict(periodo,inicio="2026-02-01",fim="2026-02-28")
    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
        list(pool.map(lambda _:chamar("POST","alertas/reprocessar",janela,204),range(6)))
    assert len([a for a in chamar("GET","alertas") if a["periodoInicio"]==janela["inicio"]])==1
    chamar("GET","alunos/2147483647",esperado=404)
    for rota,chave,entrada in [("disciplinas","idDisciplina",dict(nomeDisciplina="Optativa")),("turmas","idTurma",dict(nomeTurma="Temporária",anoLetivo=2026))]:
        descartar=chamar("POST",rota,entrada,201)[chave]
        chamar("DELETE",f"{rota}/{descartar}",esperado=204)
        chamar("DELETE",f"{rota}/{ids[rota]}",esperado=409)
    chamar("DELETE",f"instituicoes/{inst}",esperado=409)
    temporaria=chamar("POST","instituicoes",dict(escola,cnpjInstituicao="D"+sufixo),201)["idInstituicao"]
    t=login(email_admin,senha_admin,temporaria)
    chamar("DELETE",f"instituicoes/{temporaria}",esperado=204,credencial=t)

if __name__=="__main__":
    try:
        fluxo()
    finally:
        (saida/"http.json").write_text(json.dumps(casos,ensure_ascii=False,indent=2),encoding="utf8")
        print(f"{sum(c['resultado']=='OK' for c in casos)}/{len(casos)} respostas com o status esperado.")
