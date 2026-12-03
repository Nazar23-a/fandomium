<?php
$name = htmlspecialchars($item['name'] ?? '', ENT_QUOTES, 'UTF-8');
$image = htmlspecialchars($item['image'] ?? '', ENT_QUOTES, 'UTF-8');
$desc = htmlspecialchars($item['desc'] ?? '', ENT_QUOTES, 'UTF-8');
$fullDesc = htmlspecialchars($item['fullDesc'] ?? '', ENT_QUOTES, 'UTF-8');

$related = $item['relatedWith'] ?? [];
$addDate = htmlspecialchars($item['addDate'] ?? '', ENT_QUOTES, 'UTF-8');
?>

<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">

    <meta name="theme-color" content="#8B5CF6">

    <title><?= $name ?></title>

    <link rel="icon" href="fav2.ico" type="image/x-icon">
    <link rel="stylesheet" href="style.css">
</head>

<body class="body-center">

<nav>
    <a href="fandoms">FANDOMS</a>
    <a href="characters">CHARACTERS</a>
    <a href="about">ABOUT</a>
    <a href="quiz">QUIZ</a>
    <a href="report">
        <img class="some" src="report.webp" alt="Службова картинка">
    </a>
    <a href="profile">
        <img class="some" src="user.svg" alt="Службова картинка">
    </a>
</nav>

<main class="white">
    <h1><?= $name ?></h1>

    <?php if ($image): ?>
        <img class="images" src="<?= $image ?>" alt="<?= $name ?>">
    <?php endif; ?>

    <p><?= $desc ?></p>

    <section>
        <h2>Детальний опис</h2>
        <div>
            <?= nl2br($fullDesc) ?>
        </div>
    </section>

    <?php if (!empty($related)): ?>
        <?php
        $isFandomPage = basename($_SERVER['PHP_SELF']) === 'fandom.php';

        $targetJson = $isFandomPage ? 'characters.json' : 'fandoms.json';
        $targetPage = $isFandomPage ? 'character.php' : 'fandom.php';

        $allItems = file_exists($targetJson) ? (json_decode(file_get_contents($targetJson), true) ?? []) : [];

        $matchedItems = array_filter($allItems, function($el) use ($related) {
            return in_array($el['name'], $related);
        });
        ?>

        <section>
            <h2>Пов'язано з</h2>

            <div id="related-container" class="mini-cards-grid">
                <?php foreach ($matchedItems as $relItem): ?>
                    <?php
                        $relId = urlencode($relItem['id']);
                        $relName = htmlspecialchars($relItem['name'], ENT_QUOTES, 'UTF-8');
                        $relImg = htmlspecialchars($relItem['image'], ENT_QUOTES, 'UTF-8');
                        $relDesc = htmlspecialchars($relItem['desc'] ?? '', ENT_QUOTES, 'UTF-8');
                    ?>
                    <a href="<?= $targetPage ?>?id=<?= $relId ?>" class="card mini-card">
                        <img src="<?= $relImg ?>" alt="<?= $relName ?>" loading="lazy">
                        <h3 class="heading"><?= $relName ?></h3>
                        <p class="desc"><?= $relDesc ?></p>
                    </a>
                <?php endforeach; ?>
            </div>
        </section>
    <?php endif; ?>

</main>

</body>
</html>
