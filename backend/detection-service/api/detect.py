"""
    模型推理接口
"""
import logging

from fastapi import HTTPException, APIRouter
from api.schema import DetectRequest, DetectResponse, IpScore
from core.inference import score_logs
from db.database import load_logs

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s [%(name)s] %(message)s",
)
logger = logging.getLogger(__name__)

detect_router = APIRouter(prefix="/detect", tags=["检测服务"])


@detect_router.post("", response_model=DetectResponse, summary="模型检测")
def detect(req: DetectRequest):
    if req.taskId <= 0:
        logger.exception("taskId 不合法")
        raise HTTPException(status_code=400, detail="taskId 不合法")

    logs = load_logs(req.taskId)

    if logs.empty:
        logger.exception("该任务没有可检测的访问日志")
        raise HTTPException(status_code=404, detail="该任务没有可检测的访问日志")

    logger.info(f"检测任务：{req.taskId}")
    scored = score_logs(logs)

    scores = [
        IpScore(
            ip=row.ip,
            score=float(row.score),
            isAbnormal=bool(row.is_abnormal),
            lastAccessTime=row.last_access_time.strftime("%Y-%m-%d %H:%M:%S"),
        )
        for row in scored.itertuples()
    ]
    logger.info("结果组装完毕")
    return DetectResponse(
        taskId=req.taskId,
        ipCount=len(scores),
        abnormalIpCount=int(scored["is_abnormal"].sum()),
        scores=scores,
    )
