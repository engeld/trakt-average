class TraktAverage < Formula
  desc "Average your rated Trakt episodes per season and show, and write them back"
  homepage "https://github.com/engeld/trakt-average"
  url "https://github.com/engeld/trakt-average/releases/download/v0.0.6/traktaverage-v0.0.6.jar"
  sha256 "6b8ee0dbf4e0a521c9a6edde396166f4f1d1b9afdf6c4c820723a89188d8860e"

  depends_on "openjdk"

  def install
    libexec.install Dir["traktaverage-*.jar"].first => "traktaverage.jar"
    bin.write_jar_script libexec/"traktaverage.jar", "traktaverage"
  end

  test do
    assert_match "Usage: traktaverage", shell_output("#{bin}/traktaverage --help")
  end
end
