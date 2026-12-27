import logging
import uvicorn
from fastapi import APIRouter, FastAPI, Response, HTTPException
from api.detect import detect_router
from api.schema import CommonResponse
from core.inference import get_bundle

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s [%(name)s] %(message)s",
)
logger = logging.getLogger(__name__)
app = FastAPI()

api_router = APIRouter(prefix="/api")


@api_router.get("/online", summary="探活")
def health(resp: Response):
    try:
        get_bundle()
    except Exception:
        logger.exception("模型服务健康检查失败")
        return HTTPException(status_code=503, detail="模型服务不可用")
    logger.info("模型在线")
    return CommonResponse(code=200, msg="model online", data=None)


api_router.include_router(detect_router)
app.include_router(api_router)

if __name__ == '__main__':
    uvicorn.run(app, host="0.0.0.0", port=8000)
