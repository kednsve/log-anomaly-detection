import uvicorn
from fastapi import APIRouter, FastAPI
from api.detect import detect
from api.schema import DetectResponse, DetectRequest

app = FastAPI()

api_router = APIRouter(prefix="/api")


@api_router.get("/online")
def health():
    return {"code": 200, "msg": "model online", "data": None}


@api_router.post("/detect", response_model=DetectResponse)
def run_detect(req: DetectRequest):
    return detect(req)


app.include_router(api_router)

if __name__ == '__main__':
    uvicorn.run(app, host="0.0.0.0", port=8000)
