package com.alex.shopping.service.impl;

import com.alex.shopping.mapper.NoticeMapper;
import com.alex.shopping.pojo.Notice;
import com.alex.shopping.response.Result;
import com.alex.shopping.service.NoticeService;
import com.alex.shopping.service.UserService;
import com.alex.shopping.util.Utils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class NoticeServiceImpl  implements NoticeService {
    @Autowired
    private UserService userService;

    @Autowired
    private NoticeMapper noticeMapper;
    @Override
    public Result list(int page, int size, String title) {
        Page<Notice> pageInfo=new Page<>(page,size);
        QueryWrapper<Notice> wrapper = new QueryWrapper<>();
        if (!Utils.isNull(title)){
            wrapper.like("title",title);
        }
        wrapper.orderByDesc("create_time");
        Page<Notice> noticePage = noticeMapper.selectPage(pageInfo, wrapper);
        return Result.SUCCESS("获取成功").setData(noticePage);
    }

    @Override
    public Result delById(String noticeId) {
        if (noticeMapper.deleteById(noticeId)==1) {
            return Result.SUCCESS("删除成功");
        }
        return Result.FAILED("删除失败");
    }

    @Override
    public Result publish(Notice notice) {
        if (notice==null){
            return Result.FAILED("发布失败");
        }
        notice.setCreateTime(new Date());
        notice.setUserName("admin");
        //notice.setUserName(userService.getLoginUser().getUserName());
        if (noticeMapper.insert(notice)==1){
            return Result.SUCCESS("发布成功");
        }
        return Result.FAILED("发布失败");
    }

    @Override
    public Result getRecommendNotice() {
        QueryWrapper<Notice> wrapper=new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        wrapper.last("limit 1");
        List<Notice> notices = noticeMapper.selectList(wrapper);
        return Result.SUCCESS("获取成功").setData(notices.get(0));
    }

    @Override
    public Result getNotice(int page, int size) {
        Page<Notice> iPage=new Page<>(page,size);
        QueryWrapper<Notice> wrapper=new QueryWrapper<>();
        wrapper.orderByDesc("create_time");

        return Result.SUCCESS().setData(noticeMapper.selectPage(iPage,wrapper));
    }

    @Override
    public Result getNoticeById(String noticeId) {
        Notice notice = noticeMapper.selectById(noticeId);
        if (notice==null){
            return Result.FAILED("该公告不存在");
        }
        return Result.SUCCESS().setData(notice);
    }

}
