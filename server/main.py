from fastapi import FastAPI, HTTPException
from verbecc import CompleteConjugator

app = FastAPI(title="ConjuQuiz Conjugation API")
conjugator = CompleteConjugator(lang="fr")


@app.get("/health")
def health():
    return {"status": "ok"}


@app.get("/conjugate/fr/{infinitive}")
def conjugate(infinitive: str):
    try:
        data = conjugator.conjugate(infinitive.strip().lower()).get_data()
    except Exception:
        raise HTTPException(status_code=404, detail="Verb not found")
    return {"value": data}