package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.dto.response.Result;
import com.library.entity.*;
import com.library.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestDataController {

    private final LibBookMapper bookMapper;
    private final LibBookInstanceMapper instanceMapper;
    private final LibReviewMapper reviewMapper;
    private final LibBorrowRecordMapper borrowRecordMapper;
    private final SysUserMapper userMapper;

    @PostMapping("/init")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> initTestData() {
        borrowRecordMapper.delete(new LambdaQueryWrapper<LibBorrowRecord>().ge(LibBorrowRecord::getId, 100000L));
        reviewMapper.delete(new LambdaQueryWrapper<LibReview>().ge(LibReview::getId, 100000L));
        instanceMapper.delete(new LambdaQueryWrapper<LibBookInstance>().ge(LibBookInstance::getId, 100000L));
        bookMapper.delete(new LambdaQueryWrapper<LibBook>().ge(LibBook::getId, 100000L));

        List<Long> userIds = userMapper.selectList(null).stream().map(SysUser::getId).collect(Collectors.toList());

        String[][] booksData = {
            {"9787020002207", "红楼梦", "曹雪芹", "人民文学出版社", "2008", "I242.4", "古典文学,四大名著", "《红楼梦》是一部具有世界影响力的人情小说作品。"},
            {"9787020002214", "三国演义", "罗贯中", "人民文学出版社", "2010", "I242.4", "古典文学,四大名著", "《三国演义》是中国第一部长篇章回体历史演义小说。"},
            {"9787020002221", "水浒传", "施耐庵", "人民文学出版社", "2009", "I242.4", "古典文学,四大名著", "《水浒传》是中国历史上第一部用白话文写成的长篇小说。"},
            {"9787020002238", "西游记", "吴承恩", "人民文学出版社", "2011", "I242.4", "古典文学,四大名著", "《西游记》是中国古代第一部浪漫主义章回体长篇神魔小说。"},
            {"9787561345979", "百年孤独", "马尔克斯", "南海出版公司", "2017", "I775.45", "魔幻现实主义,拉美文学", "《百年孤独》是魔幻现实主义文学的代表作。"},
            {"9787020103944", "平凡的世界", "路遥", "人民文学出版社", "2005", "I247.57", "当代文学,茅盾文学奖", "《平凡的世界》是一部现实主义小说。"},
            {"9787544734653", "活着", "余华", "作家出版社", "2012", "I247.57", "当代文学,伤痕文学", "《活着》是余华的代表作。"},
            {"9787532742998", "围城", "钱钟书", "人民文学出版社", "1991", "I246.5", "现代文学,讽刺小说", "《围城》被誉为\"新儒林外史\"。"},
            {"9787544265995", "解忧杂货店", "东野圭吾", "南海出版公司", "2014", "I313.45", "日本文学,治愈系", "《解忧杂货店》是长篇奇幻温情小说。"},
            {"9787513312682", "嫌疑人X的献身", "东野圭吾", "南海出版公司", "2014", "I313.45", "日本文学,推理小说", "《嫌疑人X的献身》是长篇推理小说。"},
            {"9787530210534", "追风筝的人", "胡赛尼", "上海人民出版社", "2006", "I712.45", "美国文学,阿富汗", "《追风筝的人》是美籍阿富汗作家的第一部长篇小说。"},
            {"9787540249324", "小王子", "圣埃克苏佩里", "人民文学出版社", "2018", "I565.88", "法国文学,童话", "《小王子》是著名儿童文学短篇小说。"},
            {"9787544727208", "1984", "奥威尔", "译林出版社", "2011", "I561.45", "英国文学,反乌托邦", "《1984》是反乌托邦小说。"},
            {"9787540217785", "傲慢与偏见", "奥斯汀", "人民文学出版社", "2003", "I561.44", "英国文学,爱情小说", "《傲慢与偏见》是奥斯汀的代表作。"},
            {"9787544762778", "三体", "刘慈欣", "重庆出版社", "2008", "I247.55", "科幻小说,雨果奖", "《三体》是长篇科幻小说。"},
            {"9787506365437", "蛙", "莫言", "作家出版社", "2012", "I247.57", "当代文学,诺贝尔文学奖", "《蛙》是莫言创作的长篇小说。"},
            {"9787020014558", "子夜", "茅盾", "人民文学出版社", "2000", "I246.5", "现代文学,左翼文学", "《子夜》是茅盾创作的一部长篇小说。"},
            {"9787020024759", "家", "巴金", "人民文学出版社", "2000", "I246.5", "现代文学,激流三部曲", "《家》是巴金的长篇小说。"},
            {"9787544733083", "霍乱时期的爱情", "马尔克斯", "南海出版公司", "2015", "I775.45", "拉美文学,爱情小说", "《霍乱时期的爱情》是马尔克斯的代表作。"},
            {"9787532748006", "挪威的森林", "村上春树", "上海译文出版社", "2018", "I313.45", "日本文学,都市小说", "《挪威的森林》是长篇爱情小说。"},
            {"9787544291170", "白夜行", "东野圭吾", "南海出版公司", "2017", "I313.45", "日本文学,推理小说", "《白夜行》是东野圭吾的代表作。"},
            {"9787020146424", "额尔古纳河右岸", "迟子建", "人民文学出版社", "2019", "I247.57", "当代文学,茅盾文学奖", "迟子建所著的长篇小说。"},
            {"9787506377752", "红高粱家族", "莫言", "作家出版社", "2012", "I247.57", "当代文学,诺贝尔文学奖", "《红高粱家族》是莫言的作品。"},
            {"9787101004625", "唐诗三百首", "蘅塘退士", "中华书局", "2013", "I222.742", "唐代,诗词选集", "《唐诗三百首》是流传很广的唐诗选集。"},
            {"9787560013459", "老人与海", "海明威", "外语教学与研究出版社", "2000", "I712.45", "美国文学,中篇小说", "《老人与海》是海明威最具代表性的作品之一。"},
            {"9787540440213", "基督山伯爵", "大仲马", "湖南文艺出版社", "2011", "I565.44", "法国文学,冒险小说", "《基督山伯爵》是法国作家大仲马的杰出作品。"},
            {"9787544734257", "简·爱", "夏洛蒂·勃朗特", "译林出版社", "2015", "I561.44", "英国文学,女性文学", "《简·爱》是夏洛蒂·勃朗特创作的长篇小说。"},
            {"9787532739954", "悲惨世界", "雨果", "上海译文出版社", "2010", "I565.44", "法国文学,世界名著", "《悲惨世界》是维克多·雨果发表的一部长篇小说。"},
            {"9787020103374", "巴黎圣母院", "雨果", "人民文学出版社", "2015", "I565.44", "法国文学,浪漫主义", "《巴黎圣母院》是文学家维克多·雨果所著。"},
            {"9787532740070", "红与黑", "司汤达", "上海译文出版社", "2010", "I565.44", "法国文学,批判现实主义", "《红与黑》是司汤达创作的长篇小说。"}
        };

        List<Long> bookIds = new ArrayList<>();
        long bookId = 100001;
        for (String[] bookData : booksData) {
            LibBook book = new LibBook();
            book.setId(bookId++);
            book.setIsbn(bookData[0]);
            book.setTitle(bookData[1]);
            book.setAuthor(bookData[2]);
            book.setPublisher(bookData[3]);
            book.setPublishYear(bookData[4]);
            book.setClcCategory(bookData[5]);
            book.setTags(bookData[6]);
            book.setDescription(bookData[7]);
            book.setCoverUrl("https://picsum.photos/200/300?random=" + book.getId());
            book.setTotalQty(3 + (int)(Math.random() * 3));
            book.setAvailableQty(book.getTotalQty());
            book.setBorrowerCount((int)(Math.random() * 50));
            book.setRating(4.0 + Math.random() * 0.9);
            book.setCreateTime(LocalDateTime.now().minusDays((long)(Math.random() * 365)));
            book.setUpdateTime(book.getCreateTime());
            bookMapper.insert(book);
            bookIds.add(book.getId());
        }

        long instanceId = 200001;
        for (Long bId : bookIds) {
            for (int i = 0; i < 2; i++) {
                LibBookInstance instance = new LibBookInstance();
                instance.setId(instanceId++);
                instance.setBookId(bId);
                instance.setBarcode("TESTBC-" + String.format("%06d-%02d", bId, i));
                instance.setStatus("AVAILABLE");
                instance.setCreateTime(LocalDateTime.now().minusMonths((long)(Math.random() * 12)));
                instanceMapper.insert(instance);
            }
        }

        String[] reviewContents = {
            "这本书真是太棒了，强烈推荐！",
            "内容很精彩，读起来爱不释手。",
            "作者的文笔很好，故事情节跌宕起伏。",
            "这是我今年读过的最好的书之一。",
            "虽然开头有点慢，但后面越来越精彩。",
            "这本书改变了我对很多事情的看法。",
            "非常适合闲暇时阅读，很治愈。",
            "朋友们都推荐这本书，果然名不虚传。",
            "已经买了好几本送给朋友了。",
            "期待作者的下一部作品！"
        };

        long reviewId = 300001;
        int reviewsPerUser = Math.min(5, bookIds.size() / Math.max(1, userIds.size()));
        for (int i = 0; i < userIds.size(); i++) {
            Long uid = userIds.get(i);
            for (int j = 0; j < reviewsPerUser; j++) {
                int bookIndex = (i * reviewsPerUser + j) % bookIds.size();
                LibReview review = new LibReview();
                review.setId(reviewId++);
                review.setUserId(uid);
                review.setBookId(bookIds.get(bookIndex));
                review.setRating(3 + (int)(Math.random() * 3));
                review.setContent(reviewContents[(int)(Math.random() * reviewContents.length)] + 
                    " 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。");
                review.setSentimentScore(0.7 + Math.random() * 0.25);
                review.setStatus(Math.random() > 0.2 ? "APPROVED" : "PENDING");
                review.setCreateTime(LocalDateTime.now().minusDays((long)(Math.random() * 50)));
                reviewMapper.insert(review);
            }
        }

        String[] statuses = {"BORROWING", "RETURNED", "OVERDUE"};
        long borrowId = 400001;
        for (int i = 0; i < 20; i++) {
            LibBorrowRecord record = new LibBorrowRecord();
            record.setId(borrowId++);
            record.setUserId(userIds.get(i % userIds.size()));
            record.setBookId(bookIds.get(i % bookIds.size()));
            record.setInstanceId(200001L + i);
            LocalDateTime borrowTime = LocalDateTime.now().minusDays(5 + (long)(Math.random() * 50));
            record.setBorrowTime(borrowTime);
            record.setDueTime(borrowTime.plusDays(30));
            String status = statuses[(int)(Math.random() * statuses.length)];
            record.setStatus(status);
            if ("RETURNED".equals(status)) {
                record.setReturnTime(borrowTime.plusDays(15 + (long)(Math.random() * 15)));
            }
            record.setRenewCount((int)(Math.random() * 2));
            record.setCreateTime(borrowTime);
            borrowRecordMapper.insert(record);
        }

        return Result.success("测试数据初始化成功：30本图书、60个副本、" + (reviewId - 300001) + "条书评、20条借阅记录");
    }
}
